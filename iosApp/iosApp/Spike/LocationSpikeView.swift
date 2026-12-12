import SwiftUI
import Shared

struct LocationSpikeView: View {
    @ObservedObject private var session = RideLocationSession.shared
    @State private var summary = "No track yet"
    @Environment(\.scenePhase) private var scenePhase
    private let tick = Timer.publish(every: 5, on: .main, in: .common).autoconnect()

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("S2/S3 · Background location and battery").font(.headline)
            HStack {
                Button("Start") {
                    session.requestPermission()
                    session.start()
                }
                .buttonStyle(.borderedProminent)
                .disabled(session.running)
                Button("Stop") { session.stop() }.buttonStyle(.bordered).disabled(!session.running)
            }
            Text(summary).font(.callout.monospaced())
            Spacer()
        }
        // Only while on screen: this test measures battery.
        .onReceive(tick) { _ in if scenePhase == .active { refresh() } }
        .onAppear(perform: refresh)
    }

    private func refresh() {
        guard let file = session.file, let text = try? String(contentsOf: file, encoding: .utf8) else { return }
        summary = file.lastPathComponent + "\n" + TrackFileKt.readTrack(csv: text).describe(nowMillis: Int64(Date().timeIntervalSince1970 * 1000))
    }
}
