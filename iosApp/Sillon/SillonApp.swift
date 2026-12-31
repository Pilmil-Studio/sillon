import SwiftUI
import UIKit
import UserNotifications
import Shared

@main
struct SillonApp: App {
    @UIApplicationDelegateAdaptor(SillonAppDelegate.self) private var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView()
                .ignoresSafeArea()
        }
    }
}

final class SillonAppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    private static let followUpPrefix = "fr.pilmil.sillon.followup."

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        IosVisionBridgeRegistry.shared.register(bridge: CoreMLVisionBridge())
        UNUserNotificationCenter.current().delegate = self
        return true
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        let isFollowUp = notification.request.identifier.hasPrefix(Self.followUpPrefix)
        completionHandler(isFollowUp ? [.banner, .list, .sound] : [])
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let request = response.notification.request
        guard response.actionIdentifier == UNNotificationDefaultActionIdentifier,
              request.identifier.hasPrefix(Self.followUpPrefix) else {
            completionHandler()
            return
        }
        let entryId = request.content.userInfo["followUpEntryId"] as? String
            ?? String(request.identifier.dropFirst(Self.followUpPrefix.count))
        DispatchQueue.main.async {
            MainViewControllerKt.openFollowUp(entryId: entryId)
            completionHandler()
        }
    }
}

struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
