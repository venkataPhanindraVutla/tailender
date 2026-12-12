import SwiftUI
import GoogleMaps
import Shared

private let riderColors: [UInt32] = [0x5AA9FF, 0xFF8A66, 0x3DD9A0, 0xB98CFF, 0xFF7AB8, 0x4FD6E8, 0xB8E05A, 0xE8C39E]

private extension UIColor {
    convenience init(hex: UInt32) {
        self.init(red: CGFloat((hex >> 16) & 0xFF) / 255, green: CGFloat((hex >> 8) & 0xFF) / 255, blue: CGFloat(hex & 0xFF) / 255, alpha: 1)
    }
}

enum MapsKey {
    static let value = Bundle.main.object(forInfoDictionaryKey: "MAPS_API_KEY") as? String ?? ""
}

@MainActor
final class MapSpikeModel: ObservableObject {
    @Published var route: RouteResult?
    @Published var error: String?
    @Published var tick = 0
    private var timer: Timer?

    func load() async {
        guard route == nil else { return }
        guard !MapsKey.value.isEmpty else { error = "Add MAPS_API_KEY to Secrets.xcconfig"; return }
        let client = RoutesClient(
            http: RoutesClientKt.defaultHttpClient(),
            apiKey: MapsKey.value,
            appIdHeader: KotlinPair(first: "X-Ios-Bundle-Identifier" as NSString, second: (Bundle.main.bundleIdentifier ?? "") as NSString),
            extraHeaders: [:]
        )
        do {
            route = try await client.computeRoute(
                origin: LatLng(lat: 17.385, lng: 78.4867),
                destination: LatLng(lat: 16.0726, lng: 78.8687),
                stops: []
            )
        } catch {
            self.error = error.localizedDescription
        }
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { [weak self] _ in
            MainActor.assumeIsolated { self?.tick += 1 }
        }
    }
}

struct GoogleMapView: UIViewRepresentable {
    let night: Bool
    let route: RouteResult?
    let tick: Int

    final class Coordinator {
        var line: GMSPolyline?
        var markers: [GMSMarker] = []
    }

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> GMSMapView {
        let options = GMSMapViewOptions()
        options.camera = GMSCameraPosition(latitude: 16.75, longitude: 78.65, zoom: 8)
        return GMSMapView(options: options) // no map ID: map loads stay free
    }

    func updateUIView(_ map: GMSMapView, context: Context) {
        map.mapStyle = try? GMSMapStyle(jsonString: night ? MapStyles.shared.NIGHT : MapStyles.shared.DAY)
        guard let route else { return }
        let coords = route.points.map { CLLocationCoordinate2D(latitude: $0.lat, longitude: $0.lng) }
        guard !coords.isEmpty else { return }
        let c = context.coordinator
        if c.line == nil {
            let path = GMSMutablePath()
            coords.forEach { path.add($0) }
            c.line = GMSPolyline(path: path)
            c.line?.strokeWidth = 4
            c.line?.map = map
            c.markers = riderColors.map { hex in
                let dot = UIView(frame: CGRect(x: 0, y: 0, width: 18, height: 18))
                dot.backgroundColor = UIColor(hex: hex)
                dot.layer.cornerRadius = 9
                dot.layer.borderWidth = 2
                dot.layer.borderColor = UIColor(hex: 0x0B0C0E).cgColor
                let m = GMSMarker()
                m.iconView = dot
                m.groundAnchor = CGPoint(x: 0.5, y: 0.5)
                m.map = map
                return m
            }
        }
        c.line?.strokeColor = night ? UIColor(hex: 0xF2F2EE) : UIColor(hex: 0x111214)
        // Spread the 8 riders along the route and move each one step per second.
        for (i, m) in c.markers.enumerated() {
            m.position = coords[(tick + i * coords.count / 10) % coords.count]
        }
    }
}

struct MapSpikeView: View {
    @StateObject private var model = MapSpikeModel()
    @State private var night = true

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Toggle("S4 · Google map · Night", isOn: $night)
            if let r = model.route {
                Text("\(r.distanceMeters / 1000) km · \(r.durationSeconds / 60) min · \(r.points.count) points")
            }
            if let e = model.error { Text("Error: \(e)").foregroundStyle(.red) }
            GoogleMapView(night: night, route: model.route, tick: model.tick)
        }
        .task { await model.load() }
    }
}
