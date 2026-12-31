import UIKit
import ImageIO

// MARK: - Design tokens (aligned with ShanliuxueDesignSystem v2.0.0)

enum SLXColor {
    static let brandYellow = UIColor(red: 1.0, green: 0.949, blue: 0.008, alpha: 1)
    static let brandYellowSoft = UIColor(red: 1.0, green: 0.992, blue: 0.839, alpha: 1)
    static let brandBlack = UIColor.black
    static let surfaceDark = UIColor(red: 0.102, green: 0.102, blue: 0.102, alpha: 1)
    static let bgPrimary = UIColor.white
    static let bgPage = UIColor(red: 0.969, green: 0.969, blue: 0.969, alpha: 1)
    static let bgSubtle = UIColor(red: 0.961, green: 0.961, blue: 0.961, alpha: 1)
    static let borderDefault = UIColor(red: 0.91, green: 0.91, blue: 0.91, alpha: 1)
    static let textPrimary = UIColor(red: 0.102, green: 0.102, blue: 0.102, alpha: 1)
    static let textSecondary = UIColor(red: 0.4, green: 0.4, blue: 0.4, alpha: 1)
    static let textTertiary = UIColor(red: 0.6, green: 0.6, blue: 0.6, alpha: 1)
    static let semanticOrange = UIColor(red: 1.0, green: 0.408, blue: 0.173, alpha: 1)
    static let semanticGreen = UIColor(red: 0.122, green: 0.78, blue: 0.259, alpha: 1)
    static let semanticRed = UIColor(red: 1.0, green: 0.231, blue: 0.188, alpha: 1)
    static let semanticBlue = UIColor(red: 0.086, green: 0.467, blue: 1.0, alpha: 1)
}

extension UIView {
    func slxPinAll(to parent: UIView, insets: UIEdgeInsets = .zero) {
        translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            topAnchor.constraint(equalTo: parent.topAnchor, constant: insets.top),
            leadingAnchor.constraint(equalTo: parent.leadingAnchor, constant: insets.left),
            trailingAnchor.constraint(equalTo: parent.trailingAnchor, constant: -insets.right),
            bottomAnchor.constraint(equalTo: parent.bottomAnchor, constant: -insets.bottom)
        ])
    }

    func slxCard(corner: CGFloat = 16) {
        backgroundColor = SLXColor.bgPrimary
        layer.cornerRadius = corner
        layer.borderWidth = 1
        layer.borderColor = SLXColor.borderDefault.cgColor
    }
}

func slxLabel(_ text: String, size: CGFloat, weight: UIFont.Weight = .regular, color: UIColor = SLXColor.textPrimary, lines: Int = 0) -> UILabel {
    let l = UILabel()
    l.text = text
    l.font = .systemFont(ofSize: size, weight: weight)
    l.textColor = color
    l.numberOfLines = lines
    return l
}

func slxButton(_ title: String, style: String = "primary") -> UIButton {
    let b = UIButton(type: .system)
    b.setTitle(title, for: .normal)
    b.titleLabel?.font = .systemFont(ofSize: 15, weight: .semibold)
    b.layer.cornerRadius = 14
    b.contentEdgeInsets = UIEdgeInsets(top: 12, left: 16, bottom: 12, right: 16)
    if style == "primary" {
        b.backgroundColor = SLXColor.brandBlack
        b.setTitleColor(.white, for: .normal)
    } else {
        b.backgroundColor = SLXColor.bgPrimary
        b.setTitleColor(SLXColor.textPrimary, for: .normal)
        b.layer.borderWidth = 1.5
        b.layer.borderColor = SLXColor.brandBlack.cgColor
    }
    return b
}

func slxTag(_ text: String, color: UIColor = SLXColor.brandBlack) -> UILabel {
    let l = slxLabel(" \(text) ", size: 11, weight: .semibold, color: color == SLXColor.brandBlack ? SLXColor.textPrimary : .white, lines: 1)
    l.backgroundColor = color == SLXColor.brandBlack ? SLXColor.bgSubtle : color
    l.layer.cornerRadius = 6
    l.layer.masksToBounds = true
    l.textAlignment = .center
    return l
}

// MARK: - Dictionary helpers

extension Dictionary where Key == String, Value == Any {
    func str(_ key: String, _ fallback: String = "") -> String {
        if let v = self[key] as? String { return v }
        if let n = self[key] as? NSNumber { return n.stringValue }
        return fallback
    }
    func int(_ key: String, _ fallback: Int = 0) -> Int {
        if let n = self[key] as? NSNumber { return n.intValue }
        if let s = self[key] as? String, let n = Int(s) { return n }
        return fallback
    }
    func dbl(_ key: String, _ fallback: Double = 0) -> Double {
        if let n = self[key] as? NSNumber { return n.doubleValue }
        if let s = self[key] as? String, let n = Double(s) { return n }
        return fallback
    }
    func bool(_ key: String, _ fallback: Bool = false) -> Bool {
        if let b = self[key] as? Bool { return b }
        if let n = self[key] as? NSNumber { return n.boolValue }
        return fallback
    }
    func dict(_ key: String) -> [String: Any] { self[key] as? [String: Any] ?? [:] }
    func list(_ key: String) -> [[String: Any]] { self[key] as? [[String: Any]] ?? [] }
    func strings(_ key: String) -> [String] {
        if let arr = self[key] as? [String] { return arr }
        if let arr = self[key] as? [Any] { return arr.compactMap { $0 as? String } }
        return []
    }
    func nestedStr(_ key: String, _ sub: String, _ fallback: String = "") -> String {
        return dict(key).str(sub, fallback)
    }
}

// MARK: - Session

enum SLXSession {
    private static let tokenKey = "slx.native.accessToken"
    private static let refreshKey = "slx.native.refreshToken"
    private static let phoneKey = "slx.native.phone"
    private static let baseKey = "slx.native.apiBase"

    static var token: String? {
        get { UserDefaults.standard.string(forKey: tokenKey) }
        set { if let v = newValue, !v.isEmpty { UserDefaults.standard.set(v, forKey: tokenKey) } else { UserDefaults.standard.removeObject(forKey: tokenKey) } }
    }
    static var refreshToken: String? {
        get { UserDefaults.standard.string(forKey: refreshKey) }
        set { UserDefaults.standard.set(newValue, forKey: refreshKey) }
    }
    static var phone: String {
        get { UserDefaults.standard.string(forKey: phoneKey) ?? "" }
        set { UserDefaults.standard.set(newValue, forKey: phoneKey) }
    }
    static var apiBase: String {
        get { UserDefaults.standard.string(forKey: baseKey) ?? "http://127.0.0.1:8086" }
        set { UserDefaults.standard.set(newValue, forKey: baseKey) }
    }
    static var isLoggedIn: Bool { !(token ?? "").isEmpty }
    static func logout() {
        token = nil
        refreshToken = nil
        phone = ""
    }
}

// MARK: - API client

struct SLXResponse {
    let code: Int
    let msg: String
    let data: Any?
    var isOK: Bool { code == 200 }
    var object: [String: Any] { data as? [String: Any] ?? [:] }
    var array: [[String: Any]] { data as? [[String: Any]] ?? [] }
    var items: [[String: Any]] {
        if let d = data as? [String: Any] {
            if let items = d["items"] as? [[String: Any]] { return items }
            if let list = d["list"] as? [[String: Any]] { return list }
        }
        return array
    }
}

final class SLXAPI {
    static let shared = SLXAPI()
    static let clientID = "e5cd7e4891bf95d1d19206ce24a7b32e"

    private let session: URLSession = {
        let cfg = URLSessionConfiguration.default
        cfg.timeoutIntervalForRequest = 15
        cfg.timeoutIntervalForResource = 20
        return URLSession(configuration: cfg)
    }()

    func request(_ method: String, _ path: String, body: [String: Any]? = nil, auth: Bool = true) async -> SLXResponse {
        let base = SLXSession.apiBase.trimmingCharacters(in: CharacterSet(charactersIn: "/"))
        guard let url = URL(string: base + path) else { return SLXResponse(code: -1, msg: "接口地址无效", data: nil) }
        var req = URLRequest(url: url)
        req.httpMethod = method
        req.setValue(SLXAPI.clientID, forHTTPHeaderField: "clientid")
        req.setValue("application/json", forHTTPHeaderField: "Accept")
        if let body = body {
            req.setValue("application/json", forHTTPHeaderField: "Content-Type")
            req.httpBody = try? JSONSerialization.data(withJSONObject: body, options: [])
        }
        if auth, let token = SLXSession.token { req.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization") }
        do {
            let (data, _) = try await session.data(for: req)
            guard let json = try JSONSerialization.jsonObject(with: data) as? [String: Any] else {
                return SLXResponse(code: -1, msg: "响应格式异常", data: nil)
            }
            let code = json.int("code", -1)
            if code == 401 && auth { SLXSession.logout() }
            return SLXResponse(code: code, msg: json.str("msg", "请求失败"), data: json["data"])
        } catch {
            return SLXResponse(code: 0, msg: "无法连接后端：\(error.localizedDescription)", data: nil)
        }
    }

    func get(_ path: String, auth: Bool = true) async -> SLXResponse { await request("GET", path, body: nil, auth: auth) }
    func post(_ path: String, _ body: [String: Any] = [:], auth: Bool = true) async -> SLXResponse { await request("POST", path, body: body, auth: auth) }
    func put(_ path: String, _ body: [String: Any] = [:], auth: Bool = true) async -> SLXResponse { await request("PUT", path, body: body, auth: auth) }
    func delete(_ path: String, auth: Bool = true) async -> SLXResponse { await request("DELETE", path, body: nil, auth: auth) }
}

// MARK: - Formatting helpers

func slxCountryName(_ code: String) -> String {
    let map = ["AU": "澳大利亚", "US": "美国", "GB": "英国", "UK": "英国", "HK": "中国香港", "CA": "加拿大", "SG": "新加坡", "NZ": "新西兰", "JP": "日本", "MY": "马来西亚"]
    return map[code] ?? (code.isEmpty ? "海外" : code)
}

func slxIdentityName(_ identity: String) -> String {
    let map = ["HIGH_SCHOOL": "高中生", "UNDERGRADUATE": "大学生", "OVERSEAS_STUDENT": "留学生", "EMPLOYED": "在职人员", "OTHER": "其他", "EDUCATOR": "教育从业者"]
    return map[identity] ?? identity
}

func slxStatusName(_ status: String) -> String {
    let map = ["APPROVED": "已通过", "PENDING": "审核中", "REJECTED": "已驳回", "NONE": "未认证", "PUBLISHED": "已发布", "COMPLETED": "已完成", "PENDING_CONFIRM": "待确认", "ACCEPTED": "已接受", "CANCELLED": "已取消"]
    return map[status] ?? status
}

func slxDateShort(_ raw: String) -> String {
    guard raw.count >= 10 else { return raw }
    return String(raw.prefix(10))
}


// MARK: - Animated GIF helper (小闪小兔 dynamic asset)

func slxAnimatedImage(named name: String, ext: String = "gif") -> UIImage? {
    guard let url = Bundle.main.url(forResource: name, withExtension: ext),
          let data = try? Data(contentsOf: url),
          let source = CGImageSourceCreateWithData(data as CFData, nil) else { return nil }
    let count = CGImageSourceGetCount(source)
    guard count > 1 else { return UIImage(data: data) }
    var frames: [UIImage] = []
    var duration: Double = 0
    for i in 0..<count {
        guard let cg = CGImageSourceCreateImageAtIndex(source, i, nil) else { continue }
        let delay = (CGImageSourceCopyPropertiesAtIndex(source, i, nil) as? [CFString: Any])
            .flatMap { ($0[kCGImagePropertyGIFDictionary] as? [CFString: Any])?[kCGImagePropertyGIFUnclampedDelayTime] as? NSNumber }
            .map { max(0.02, $0.doubleValue) } ?? 0.14
        duration += delay
        frames.append(UIImage(cgImage: cg))
    }
    return frames.isEmpty ? UIImage(data: data) : UIImage.animatedImage(with: frames, duration: duration)
}
