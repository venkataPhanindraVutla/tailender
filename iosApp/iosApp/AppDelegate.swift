import UIKit
import GoogleMaps

final class AppDelegate: NSObject, UIApplicationDelegate {
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
        if !MapsKey.value.isEmpty { GMSServices.provideAPIKey(MapsKey.value) }
        // If iOS relaunched us in the background mid-test, restart updates right away.
        if RideLocationSession.wasRunning {
            MainActor.assumeIsolated { RideLocationSession.shared.start(relaunched: true) }
        }
        return true
    }
}
