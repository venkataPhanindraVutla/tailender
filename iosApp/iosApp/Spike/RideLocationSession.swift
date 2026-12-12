import CoreLocation
import UIKit
import Shared

/// S2/S3 risk test: live location updates that keep running in the background, one CSV line per fix.
@MainActor
final class RideLocationSession: ObservableObject {
    static let shared = RideLocationSession()
    private static let runningKey = "spike.trackRunning"
    private static let fileKey = "spike.trackFile"

    private let manager = CLLocationManager()
    private var background: CLBackgroundActivitySession?
    private var task: Task<Void, Never>?
    private(set) var file: URL?
    private var lastWrittenMillis: Int64 = 0
    private var wasStationary = false
    @Published private(set) var running = false

    static var wasRunning: Bool { UserDefaults.standard.bool(forKey: runningKey) }
    private static var dir: URL { FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0] }
    private static func now() -> Int64 { Int64(Date().timeIntervalSince1970 * 1000) }

    func requestPermission() { manager.requestWhenInUseAuthorization() }

    /// Call from the visible screen, or from AppDelegate after the system relaunches the app.
    func start(relaunched: Bool = false) {
        guard task == nil else { return }
        UIDevice.current.isBatteryMonitoringEnabled = true
        if relaunched, let name = UserDefaults.standard.string(forKey: Self.fileKey) {
            file = Self.dir.appendingPathComponent(name)
            append("\(RelaunchedMarker()),\(Self.now())")
        } else {
            let name = "track-\(Self.now()).csv"
            file = Self.dir.appendingPathComponent(name)
            UserDefaults.standard.set(name, forKey: Self.fileKey)
        }
        UserDefaults.standard.set(true, forKey: Self.runningKey)
        background = CLBackgroundActivitySession()
        running = true
        task = Task { [weak self] in
            do {
                for try await update in CLLocationUpdate.liveUpdates() {
                    guard let self else { continue }
                    // iOS pauses updates when the phone is still; mark it so stops aren't read as dropouts.
                    if update.isStationary != self.wasStationary {
                        self.wasStationary = update.isStationary
                        self.append("# \(update.isStationary ? "stationary" : "moving"),\(Self.now())")
                    }
                    if let loc = update.location { self.record(loc) }
                }
            } catch {
                self?.append("# updates ended: \(error)")
            }
        }
    }

    func stop() {
        // A killed app never gets here, so a track without this line was killed.
        if task != nil { append("\(TrackFileKt.STOPPED_MARKER),\(Self.now())") }
        task?.cancel()
        task = nil
        background?.invalidate()
        background = nil
        running = false
        UserDefaults.standard.set(false, forKey: Self.runningKey)
    }

    private func record(_ loc: CLLocation) {
        let t = Int64(loc.timestamp.timeIntervalSince1970 * 1000)
        // iOS delivers about 1 Hz; log every 5 s like Android so the battery numbers compare.
        guard t - lastWrittenMillis >= 4_500 else { return }
        lastWrittenMillis = t
        let level = UIDevice.current.batteryLevel
        let fix = Fix(
            tMillis: t,
            lat: loc.coordinate.latitude,
            lng: loc.coordinate.longitude,
            accuracyM: loc.horizontalAccuracy,
            speedMps: loc.speed >= 0 ? KotlinDouble(value: loc.speed) : nil,
            batteryPct: level < 0 ? -1 : Int32((level * 100).rounded()),
            // Proxy: false only once the phone is locked.
            screenOn: UIApplication.shared.isProtectedDataAvailable
        )
        append(fix.toCsvLine())
    }

    private func append(_ line: String) {
        guard let file, let data = (line + "\n").data(using: .utf8) else { return }
        if let h = try? FileHandle(forWritingTo: file) {
            defer { try? h.close() }
            _ = try? h.seekToEnd()
            try? h.write(contentsOf: data)
        } else {
            try? data.write(to: file, options: .atomic)
        }
    }
}

private func RelaunchedMarker() -> String { TrackFileKt.RELAUNCHED_MARKER }
