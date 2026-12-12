import SwiftUI
import Shared

struct RootView: View {
    var body: some View {
        TabView {
            RealtimeSpikeView().padding(20).tabItem { Label("Live", systemImage: "dot.radiowaves.left.and.right") }
            LocationSpikeView().padding(20).tabItem { Label("Location", systemImage: "location") }
            MapSpikeView().padding(20).tabItem { Label("Map", systemImage: "map") }
        }
    }
}
