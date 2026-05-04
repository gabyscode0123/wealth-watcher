import Foundation

struct User {
    var username: String
    var password: String
    var loggedIn: Bool

    func csvLine() -> String {
        "\(username),\(password),\(loggedIn)\n"
    }
}

struct Transaction {
    var description: String
    var amount: Double
    var recurring: Bool

    func csvFragment() -> String {
        ",\(description),\(formatDouble(amount)),\(recurring)"
    }
}

struct TransactionMonth {
    var incomeList: [Transaction] = []
    var expenseList: [Transaction] = []

    var isEmpty: Bool { incomeList.isEmpty && expenseList.isEmpty }

    mutating func setIncomeList(_ transactions: [Transaction]) {
        incomeList = transactions.compactMap { normalized($0) }
    }

    mutating func setExpenseList(_ transactions: [Transaction]) {
        expenseList = transactions.compactMap { normalized($0) }
    }

    func totalIncome() -> Double {
        incomeList.reduce(0) { $0 + $1.amount }
    }

    func totalExpense() -> Double {
        expenseList.reduce(0) { $0 + $1.amount }
    }

    func csv() -> String {
        "incomeList\(incomeList.map { $0.csvFragment() }.joined())\n" +
        "expenseList\(expenseList.map { $0.csvFragment() }.joined())\n"
    }

    private func normalized(_ transaction: Transaction) -> Transaction? {
        let description = transaction.description.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !description.isEmpty, transaction.amount != 0 else { return nil }
        return Transaction(description: description, amount: abs(transaction.amount), recurring: transaction.recurring)
    }
}

struct TransactionYear {
    var months: [TransactionMonth] = Array(repeating: TransactionMonth(), count: 12)
    var currentMonthIndex = 0

    mutating func month(_ index: Int) -> TransactionMonth {
        guard (0..<12).contains(index) else { return TransactionMonth() }
        return months[index]
    }

    mutating func setMonth(_ index: Int, _ month: TransactionMonth) {
        guard (0..<12).contains(index) else { return }
        months[index] = month
        currentMonthIndex = index
    }

    mutating func updateCurrentMonthIndex() {
        for index in 0..<months.count where !months[index].isEmpty {
            currentMonthIndex = index
        }
    }

    func csv() -> String {
        months.enumerated().filter { !$0.element.isEmpty }.map { index, month in
            "month,\(index)\n\(month.csv())"
        }.joined()
    }
}

struct AllTime {
    var username: String
    var years: [Int: TransactionYear] = [:]
    var currentYearIndex = 0
    var startingBalance: Double
    var targetBalance: Double

    mutating func year(_ key: Int) -> TransactionYear {
        if years[key] == nil {
            years[key] = TransactionYear()
            updateCurrentYearIndex()
        }
        return years[key] ?? TransactionYear()
    }

    mutating func setYear(_ key: Int, _ year: TransactionYear) {
        years[key] = year
        updateCurrentYearIndex()
    }

    mutating func updateCurrentYearIndex() {
        currentYearIndex = years.keys.max() ?? -1
    }

    mutating func selectedMonth(year: Int, month: Int) -> TransactionMonth {
        var selectedYear = self.year(year)
        return selectedYear.month(month)
    }

    mutating func setSelectedMonth(year: Int, month: Int, value: TransactionMonth) {
        var selectedYear = self.year(year)
        selectedYear.setMonth(month, value)
        setYear(year, selectedYear)
    }

    func totalIncome() -> Double {
        years.values.flatMap(\.months).reduce(0) { $0 + $1.totalIncome() }
    }

    func totalExpense() -> Double {
        years.values.flatMap(\.months).reduce(0) { $0 + $1.totalExpense() }
    }

    func disposableIncome() -> Double {
        startingBalance + totalIncome() - totalExpense() - targetBalance
    }

    func csv() -> String {
        var output = "allTime,\(username),\(formatDouble(startingBalance)),\(formatDouble(targetBalance))\n"
        for key in years.keys.sorted() {
            output += "year,\(key)\n"
            output += years[key]?.csv() ?? ""
        }
        return output
    }
}

enum DataStore {
    private static let userFile = "userNew.csv"
    private static let allTimeFile = "newAllTime.csv"

    static func loadUsers() -> [User] {
        parseUsers(readDocuments(userFile) ?? readBundle("user", "csv") ?? "")
    }

    static func saveUsers(_ users: [User]) {
        writeDocuments(userFile, users.map { $0.csvLine() }.joined())
    }

    static func loadAllTime() -> [AllTime] {
        parseAllTime(readDocuments(allTimeFile) ?? readBundle("all_time", "csv") ?? "")
    }

    static func saveAllTime(_ allTime: [AllTime]) {
        writeDocuments(allTimeFile, allTime.map { $0.csv() }.joined())
    }

    private static func readBundle(_ name: String, _ ext: String) -> String? {
        guard let url = Bundle.main.url(forResource: name, withExtension: ext) else { return nil }
        return try? String(contentsOf: url)
    }

    private static func documentsURL(_ fileName: String) -> URL? {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first?.appendingPathComponent(fileName)
    }

    private static func readDocuments(_ fileName: String) -> String? {
        guard let url = documentsURL(fileName), FileManager.default.fileExists(atPath: url.path) else { return nil }
        return try? String(contentsOf: url)
    }

    private static func writeDocuments(_ fileName: String, _ text: String) {
        guard let url = documentsURL(fileName) else { return }
        try? text.write(to: url, atomically: true, encoding: .utf8)
    }

    private static func parseUsers(_ csv: String) -> [User] {
        csv.split(whereSeparator: \.isNewline).compactMap { line in
            let tokens = line.split(separator: ",", omittingEmptySubsequences: false).map { $0.trimmingCharacters(in: .whitespaces) }
            guard tokens.count == 3 else { return nil }
            return User(username: tokens[0], password: tokens[1], loggedIn: Bool(tokens[2]) ?? false)
        }
    }

    private static func parseAllTime(_ csv: String) -> [AllTime] {
        var list: [AllTime] = []
        var currentAllTimeIndex: Int?
        var currentYearKey: Int?

        for rawLine in csv.split(whereSeparator: \.isNewline) {
            let tokens = rawLine.split(separator: ",", omittingEmptySubsequences: false).map { $0.trimmingCharacters(in: .whitespaces) }
            guard let first = tokens.first else { continue }

            switch first {
            case "allTime" where tokens.count == 4:
                list.append(AllTime(username: tokens[1], startingBalance: Double(tokens[2]) ?? 0, targetBalance: Double(tokens[3]) ?? 0))
                currentAllTimeIndex = list.count - 1
                currentYearKey = nil
            case "year" where tokens.count == 2:
                guard let allTimeIndex = currentAllTimeIndex, let key = Int(tokens[1]) else { continue }
                list[allTimeIndex].setYear(key, TransactionYear())
                currentYearKey = key
            case "month" where tokens.count == 2:
                guard let allTimeIndex = currentAllTimeIndex, let yearKey = currentYearKey, let monthIndex = Int(tokens[1]) else { continue }
                var year = list[allTimeIndex].year(yearKey)
                year.setMonth(monthIndex, TransactionMonth())
                list[allTimeIndex].setYear(yearKey, year)
            case "incomeList", "expenseList":
                guard let allTimeIndex = currentAllTimeIndex, let yearKey = currentYearKey else { continue }
                var year = list[allTimeIndex].year(yearKey)
                let monthIndex = year.currentMonthIndex
                var month = year.month(monthIndex)
                let transactions = stride(from: 1, to: tokens.count, by: 3).compactMap { index -> Transaction? in
                    guard index + 2 < tokens.count else { return nil }
                    return Transaction(description: tokens[index], amount: Double(tokens[index + 1]) ?? 0, recurring: Bool(tokens[index + 2]) ?? false)
                }
                if first == "incomeList" {
                    transactions.forEach { if let valid = normalize($0) { month.incomeList.append(valid) } }
                } else {
                    transactions.forEach { if let valid = normalize($0) { month.expenseList.append(valid) } }
                }
                year.setMonth(monthIndex, month)
                list[allTimeIndex].setYear(yearKey, year)
            default:
                continue
            }
        }
        return list
    }

    private static func normalize(_ transaction: Transaction) -> Transaction? {
        let description = transaction.description.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !description.isEmpty, transaction.amount != 0 else { return nil }
        return Transaction(description: description, amount: abs(transaction.amount), recurring: transaction.recurring)
    }
}

func formatDouble(_ value: Double) -> String {
    let formatter = NumberFormatter()
    formatter.locale = Locale(identifier: "en_US_POSIX")
    formatter.minimumFractionDigits = 0
    formatter.maximumFractionDigits = 12
    formatter.numberStyle = .decimal
    formatter.usesGroupingSeparator = false
    return formatter.string(from: NSNumber(value: value)) ?? "\(value)"
}
