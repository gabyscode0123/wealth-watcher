import UIKit

@main
final class AppDelegate: UIResponder, UIApplicationDelegate {
    var window: UIWindow?

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
        window = UIWindow(frame: UIScreen.main.bounds)
        window?.rootViewController = AppCoordinator.shared.start()
        window?.makeKeyAndVisible()
        return true
    }
}

final class AppCoordinator {
    static let shared = AppCoordinator()
    private init() {}

    var users: [User] = []
    var allTime: [AllTime] = []

    func start() -> UIViewController {
        loadData()
        return UINavigationController(rootViewController: users.contains { $0.loggedIn } ? MainViewController() : LoginViewController())
    }

    func loadData() {
        users = DataStore.loadUsers()
        allTime = DataStore.loadAllTime()
    }

    func saveData() {
        DataStore.saveUsers(users)
        DataStore.saveAllTime(allTime)
    }

    func loggedInUser() -> User? {
        users.first { $0.loggedIn }
    }

    func allTimeForLoggedInUser(createIfNeeded: Bool = true) -> AllTime? {
        guard let username = loggedInUser()?.username else { return nil }
        if let index = allTime.firstIndex(where: { $0.username == username }) {
            return allTime[index]
        }
        guard createIfNeeded else { return nil }
        let item = AllTime(username: username, startingBalance: 0, targetBalance: 0)
        allTime.append(item)
        return item
    }

    func replaceAllTime(_ item: AllTime) {
        if let index = allTime.firstIndex(where: { $0.username == item.username }) {
            allTime[index] = item
        } else {
            allTime.append(item)
        }
    }
}
