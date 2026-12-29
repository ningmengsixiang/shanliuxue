import UIKit

final class MainTabBarController: UITabBarController {
    override func viewDidLoad() {
        super.viewDidLoad()
        tabBar.backgroundColor = SLXColor.bgPrimary
        tabBar.tintColor = SLXColor.brandBlack
        tabBar.unselectedItemTintColor = SLXColor.textTertiary

        let home = HomeViewController()
        let explore = ExploreViewController()
        let community = CommunityViewController()
        let messages = MessagesViewController()
        let me = MeViewController()

        viewControllers = [
            wrap(home, title: "首页", symbol: "house.fill"),
            wrap(explore, title: "院校", symbol: "building.columns.fill"),
            wrap(community, title: "圈子", symbol: "bubble.left.and.bubble.right.fill"),
            wrap(messages, title: "消息", symbol: "bell.fill"),
            wrap(me, title: "我的", symbol: "person.fill")
        ]
    }

    private func wrap(_ vc: UIViewController, title: String, symbol: String) -> UINavigationController {
        let nav = UINavigationController(rootViewController: vc)
        nav.tabBarItem.title = title
        if #available(iOS 13.0, *) {
            nav.tabBarItem.image = UIImage(systemName: symbol)
        }
        let appearance = UINavigationBarAppearance()
        appearance.configureWithOpaqueBackground()
        appearance.backgroundColor = SLXColor.bgPrimary
        appearance.shadowColor = SLXColor.borderDefault
        appearance.titleTextAttributes = [.foregroundColor: SLXColor.textPrimary, .font: UIFont.systemFont(ofSize: 17, weight: .semibold)]
        nav.navigationBar.standardAppearance = appearance
        nav.navigationBar.scrollEdgeAppearance = appearance
        return nav
    }
}
