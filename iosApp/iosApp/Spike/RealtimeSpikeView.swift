import SwiftUI
import Shared

@MainActor
final class RealtimeSpikeModel: ObservableObject {
    let riderId = "ios-\(Int.random(in: 1000...9999))"
    let configured: Bool
    private let probe: RealtimeProbe
    private var watchers: [Closeable] = []
    private var timer: Timer?

    @Published var status = "not joined"
    @Published var peers: [String] = []
    @Published var log: [(from: String, delayMs: Int64)] = []
    @Published var error: String?
    @Published private(set) var median = "–"
    private var allDelays: [KotlinLong] = [] // the pass rule is the median over the whole 20 min

    init() {
        let url = Bundle.main.object(forInfoDictionaryKey: "SUPABASE_URL") as? String ?? ""
        let key = Bundle.main.object(forInfoDictionaryKey: "SUPABASE_ANON_KEY") as? String ?? ""
        configured = !url.isEmpty && !key.isEmpty
        probe = RealtimeProbe(client: SupabaseKt.createSupabase(url: configured ? url : "https://example.invalid", anonKey: configured ? key : "none", engine: nil, persistSession: true))
        watchers = [
            probe.watchStatus { [weak self] in self?.status = $0 },
            probe.watchPeers { [weak self] in self?.peers = Array($0).sorted() },
            probe.watchIncoming { [weak self] p in
                guard let self else { return }
                let d = RealtimeProbeKt.nowMillis() - p.sentAtMillis
                allDelays.append(KotlinLong(value: d))
                median = DelayStatsKt.medianDelayMs(delays: allDelays).map { "\($0.int64Value) ms" } ?? "–"
                log.insert((p.riderId, d), at: 0)
                if log.count > 20 { log.removeLast() }
            },
        ]
    }

    func join(_ rideId: String) {
        error = nil
        probe.joinAsync(rideId: rideId, riderId: riderId) { [weak self] msg in self?.error = msg }
    }

    func setSending(_ on: Bool) {
        timer?.invalidate()
        timer = nil
        guard on else { return }
        let send = { [probe, riderId] in
            probe.sendAsync(p: ProbePosition(riderId: riderId, lat: 17.385, lng: 78.4867, sentAtMillis: RealtimeProbeKt.nowMillis()))
        }
        send()
        timer = Timer.scheduledTimer(withTimeInterval: 5, repeats: true) { _ in send() }
    }

    deinit { watchers.forEach { $0.close() } }
}

struct RealtimeSpikeView: View {
    @StateObject private var model = RealtimeSpikeModel()
    @State private var rideId = "test-ride"
    @State private var sending = false

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("S1 · Live updates · me: \(model.riderId)").font(.headline)
            if !model.configured { Text("Add keys to iosApp/Configuration/Secrets.xcconfig").foregroundStyle(.orange) }
            TextField("Ride id", text: $rideId).textFieldStyle(.roundedBorder)
            HStack {
                Button("Join") { model.join(rideId) }.buttonStyle(.borderedProminent)
                Toggle("Send every 5 s", isOn: $sending).onChange(of: sending) { _, on in model.setSending(on) }
            }
            Text("Status: \(model.status)")
            if let e = model.error { Text("Error: \(e)").foregroundStyle(.red) }
            Text("Peers: \(model.peers.joined(separator: ", "))")
            Text("Median delay (all messages): \(model.median)")
            List(Array(model.log.enumerated()), id: \.offset) { _, r in Text("\(r.from)  \(r.delayMs) ms") }
                .listStyle(.plain)
        }
    }
}
