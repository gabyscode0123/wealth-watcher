import UIKit

private enum Aero {
    static let blue = UIColor(hex: 0x0479CC)
    static let blueDark = UIColor(hex: 0x0032DB)
    static let green = UIColor(hex: 0x71AB23)
    static let orange = UIColor(hex: 0xD55E0F)
    static let top = UIColor(hex: 0xD9F0FF)
    static let middle = UIColor(hex: 0xE4F7D0)
    static let bottom = UIColor(hex: 0xFFF0C8)
    static let hint = UIColor(hex: 0x50B6EA)
}

private let monthLabels = ["JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"]

class AeroViewController: UIViewController {
    override func viewDidLoad() {
        super.viewDidLoad()
        navigationController?.setNavigationBarHidden(true, animated: false)
        view.addAeroBackground()
    }

    func toast(_ message: String) {
        let alert = UIAlertController(title: nil, message: message, preferredStyle: .alert)
        present(alert, animated: true)
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.1) { alert.dismiss(animated: true) }
    }

    func setRoot(_ viewController: UIViewController) {
        navigationController?.setViewControllers([viewController], animated: true)
    }

    func addBackButton(action: Selector = #selector(goBack)) {
        let button = UIButton(type: .system)
        let image = UIImage(systemName: "chevron.left")?
            .withConfiguration(UIImage.SymbolConfiguration(pointSize: 18, weight: .bold))
        button.setImage(image, for: .normal)
        button.tintColor = Aero.blueDark
        button.backgroundColor = UIColor.white.withAlphaComponent(0.24)
        button.layer.cornerRadius = 22
        button.layer.borderColor = Aero.hint.cgColor
        button.layer.borderWidth = 1
        button.translatesAutoresizingMaskIntoConstraints = false
        button.addTarget(self, action: action, for: .touchUpInside)
        button.accessibilityLabel = "Back"
        view.addSubview(button)

        NSLayoutConstraint.activate([
            button.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 12),
            button.leadingAnchor.constraint(equalTo: view.safeAreaLayoutGuide.leadingAnchor, constant: 16),
            button.widthAnchor.constraint(equalToConstant: 44),
            button.heightAnchor.constraint(equalToConstant: 44)
        ])
    }

    @objc func goBack() {
        navigationController?.popViewController(animated: true)
    }
}

final class LoginViewController: AeroViewController {
    private let usernameField = UITextField.aeroField("Enter your username")
    private let passwordField = UITextField.aeroField("Enter your password", secure: true)

    override func viewDidLoad() {
        super.viewDidLoad()

        let title = UILabel.heading("Wealth Watcher")
        let image = UIImageView(image: UIImage(named: "wealth_watcher_logo"))
        image.contentMode = .scaleAspectFit
        image.heightAnchor.constraint(equalToConstant: 80).isActive = true
        image.widthAnchor.constraint(equalToConstant: 80).isActive = true

        let loginButton = UIButton.aeroButton("LOGIN", color: Aero.green, width: 212, height: 56, radius: 20)
        loginButton.addTarget(self, action: #selector(login), for: .touchUpInside)

        let register = UIButton(type: .system)
        register.setTitle("Register a new account", for: .normal)
        register.setTitleColor(Aero.orange, for: .normal)
        register.titleLabel?.font = .boldSystemFont(ofSize: 14)
        register.addTarget(self, action: #selector(openRegister), for: .touchUpInside)

        let stack = UIStackView(arrangedSubviews: [title, usernameField, passwordField, image, loginButton, register])
        stack.axis = .vertical
        stack.alignment = .center
        stack.spacing = 16
        stack.setCustomSpacing(18, after: title)
        stack.setCustomSpacing(20, after: passwordField)
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)

        NSLayoutConstraint.activate([
            usernameField.widthAnchor.constraint(equalTo: view.safeAreaLayoutGuide.widthAnchor, constant: -88),
            passwordField.widthAnchor.constraint(equalTo: usernameField.widthAnchor),
            stack.centerYAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerYAnchor),
            stack.centerXAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerXAnchor)
        ])
    }

    @objc private func login() {
        let username = usernameField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        let password = passwordField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        guard !username.isEmpty, !password.isEmpty else { toast("Please enter both username and password"); return }
        guard !AppCoordinator.shared.users.isEmpty else { toast("No users found. Please create an account."); return }

        for index in AppCoordinator.shared.users.indices where AppCoordinator.shared.users[index].username == username && AppCoordinator.shared.users[index].password == password {
            AppCoordinator.shared.users[index].loggedIn = true
            AppCoordinator.shared.saveData()
            setRoot(MainViewController())
            return
        }
        toast("Invalid username or password")
    }

    @objc private func openRegister() {
        navigationController?.pushViewController(CreateLoginViewController(), animated: true)
    }
}

final class CreateLoginViewController: AeroViewController {
    private let usernameField = UITextField.aeroField("Enter your username")
    private let passwordField = UITextField.aeroField("Enter your password", secure: true)
    private let confirmField = UITextField.aeroField("Confirm your password", secure: true)

    override func viewDidLoad() {
        super.viewDidLoad()
        addBackButton()

        let title = UILabel.heading("Create Account")
        let button = UIButton.aeroButton("REGISTER", color: Aero.green, width: 212, height: 56, radius: 20)
        button.addTarget(self, action: #selector(createAccount), for: .touchUpInside)

        let stack = UIStackView(arrangedSubviews: [title, usernameField, passwordField, confirmField, button])
        stack.axis = .vertical
        stack.alignment = .center
        stack.spacing = 12
        stack.setCustomSpacing(18, after: title)
        stack.setCustomSpacing(18, after: confirmField)
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)

        NSLayoutConstraint.activate([
            usernameField.widthAnchor.constraint(equalTo: view.safeAreaLayoutGuide.widthAnchor, constant: -72),
            passwordField.widthAnchor.constraint(equalTo: usernameField.widthAnchor),
            confirmField.widthAnchor.constraint(equalTo: usernameField.widthAnchor),
            stack.centerYAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerYAnchor),
            stack.centerXAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerXAnchor)
        ])
    }

    @objc private func createAccount() {
        let username = usernameField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        let password = passwordField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        let confirm = confirmField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        guard !username.isEmpty, !password.isEmpty, !confirm.isEmpty else { toast("All fields are required"); return }
        guard password == confirm else { toast("Passwords do not match"); return }
        guard !AppCoordinator.shared.users.contains(where: { $0.username == username }) else { toast("Account already exists"); return }

        AppCoordinator.shared.users.append(User(username: username, password: password, loggedIn: false))
        AppCoordinator.shared.saveData()
        toast("Account created successfully")
        navigationController?.popViewController(animated: true)
    }
}

final class MainViewController: AeroViewController {
    override func viewDidLoad() {
        super.viewDidLoad()
        guard AppCoordinator.shared.loggedInUser() != nil else { setRoot(LoginViewController()); return }

        let income = UIButton.aeroButton("INCOME & EXPENSES", color: Aero.blue, width: 240, height: 60, radius: 20)
        let analysis = UIButton.aeroButton("INSIGHTS", color: Aero.green, width: 240, height: 60, radius: 20)
        let logo = UIImageView(image: UIImage(named: "wealth_watcher_logo"))
        logo.contentMode = .scaleAspectFit
        logo.heightAnchor.constraint(equalToConstant: 150).isActive = true
        logo.widthAnchor.constraint(equalToConstant: 150).isActive = true
        let logout = UIButton.aeroButton("LOG OUT", color: Aero.orange, width: 240, height: 56, radius: 18)

        income.addTarget(self, action: #selector(openIncomeExpense), for: .touchUpInside)
        analysis.addTarget(self, action: #selector(openAnalysis), for: .touchUpInside)
        logout.addTarget(self, action: #selector(logoutUser), for: .touchUpInside)

        let stack = UIStackView(arrangedSubviews: [income, analysis, logo, logout])
        stack.axis = .vertical
        stack.alignment = .center
        stack.spacing = 18
        stack.setCustomSpacing(28, after: analysis)
        stack.setCustomSpacing(28, after: logo)
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.centerXAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerXAnchor),
            stack.centerYAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerYAnchor)
        ])
    }

    @objc private func openIncomeExpense() {
        AppCoordinator.shared.saveData()
        navigationController?.pushViewController(IncomeExpenseViewController(), animated: true)
    }

    @objc private func openAnalysis() {
        AppCoordinator.shared.saveData()
        navigationController?.pushViewController(AnalysisViewController(), animated: true)
    }

    @objc private func logoutUser() {
        for index in AppCoordinator.shared.users.indices {
            AppCoordinator.shared.users[index].loggedIn = false
        }
        AppCoordinator.shared.saveData()
        setRoot(LoginViewController())
    }
}

final class IncomeExpenseViewController: AeroViewController {
    private var selectedYear = Calendar.current.component(.year, from: Date())
    private var selectedMonth = Calendar.current.component(.month, from: Date()) - 1
    private var currentAllTime = AppCoordinator.shared.allTimeForLoggedInUser() ?? AllTime(username: "", startingBalance: 0, targetBalance: 0)
    private var incomeRows: [(UITextField, UITextField)] = []
    private var expenseRows: [(UITextField, UITextField)] = []
    private let incomeStack = UIStackView()
    private let expenseStack = UIStackView()
    private let startingField = UITextField.plainAmountField()
    private let goalField = UITextField.plainAmountField()
    private let monthButton = UIButton.dropdownButton()
    private let yearButton = UIButton(type: .system)
    private let scrollView = UIScrollView()

    override func viewDidLoad() {
        super.viewDidLoad()
        addBackButton(action: #selector(saveAndGoBack))

        if !currentAllTime.years.isEmpty {
            currentAllTime.updateCurrentYearIndex()
            selectedYear = currentAllTime.currentYearIndex
            var year = currentAllTime.year(selectedYear)
            year.updateCurrentMonthIndex()
            selectedMonth = year.currentMonthIndex
        }
        selectedYear = min(max(selectedYear, 2020), 2030)
        selectedMonth = min(max(selectedMonth, 0), monthLabels.count - 1)
        buildUI()
        refreshRows()
    }

    private func buildUI() {
        let content = UIStackView()
        content.axis = .vertical
        content.spacing = 8
        content.translatesAutoresizingMaskIntoConstraints = false
        scrollView.alwaysBounceVertical = true
        scrollView.keyboardDismissMode = .interactive
        scrollView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(scrollView)
        scrollView.addSubview(content)

        updateMonthButton()
        monthButton.menu = UIMenu(children: monthActions())
        monthButton.showsMenuAsPrimaryAction = true
        updateYearButton()
        yearButton.menu = UIMenu(children: yearActions())
        yearButton.showsMenuAsPrimaryAction = true
        yearButton.applyDropdownStyle()

        let topRow = UIStackView(arrangedSubviews: [labeled("Month", monthButton), labeled("Year", yearButton)])
        topRow.axis = .horizontal
        topRow.distribution = .fillEqually
        topRow.spacing = 10

        incomeStack.axis = .vertical
        expenseStack.axis = .vertical
        content.addArrangedSubview(topRow)
        content.addArrangedSubview(sectionTitle("Income", color: Aero.green))
        content.addArrangedSubview(headerRow())
        content.addArrangedSubview(incomeStack)
        content.addArrangedSubview(addButton(color: Aero.green, action: #selector(addIncomeRow)))
        content.addArrangedSubview(sectionTitle("Expenses", color: Aero.orange))
        content.addArrangedSubview(headerRow())
        content.addArrangedSubview(expenseStack)
        content.addArrangedSubview(addButton(color: Aero.orange, action: #selector(addExpenseRow)))
        content.addArrangedSubview(amountLine("Your Funds:", field: startingField))
        content.addArrangedSubview(amountLine("Your Goal:", field: goalField))

        let save = UIButton.aeroButton("SAVE", color: Aero.green, width: 212, height: 56, radius: 20)
        save.addTarget(self, action: #selector(saveAndReturn), for: .touchUpInside)
        content.addArrangedSubview(centered(save))

        NSLayoutConstraint.activate([
            scrollView.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 56),
            scrollView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scrollView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scrollView.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            content.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor, constant: 20),
            content.leadingAnchor.constraint(equalTo: scrollView.contentLayoutGuide.leadingAnchor, constant: 36),
            content.trailingAnchor.constraint(equalTo: scrollView.contentLayoutGuide.trailingAnchor, constant: -36),
            content.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -28),
            content.widthAnchor.constraint(equalTo: scrollView.frameLayoutGuide.widthAnchor, constant: -72)
        ])

        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillChangeFrame), name: UIResponder.keyboardWillChangeFrameNotification, object: nil)
        NotificationCenter.default.addObserver(self, selector: #selector(keyboardWillHide), name: UIResponder.keyboardWillHideNotification, object: nil)
    }

    private func refreshRows() {
        incomeRows.removeAll()
        expenseRows.removeAll()
        incomeStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        expenseStack.arrangedSubviews.forEach { $0.removeFromSuperview() }

        let month = currentAllTime.selectedMonth(year: selectedYear, month: selectedMonth)
        (month.incomeList.isEmpty ? [Transaction(description: "", amount: 0, recurring: false)] : month.incomeList).forEach { addRow(to: incomeStack, rows: &incomeRows, transaction: $0, descriptionHint: "Source") }
        (month.expenseList.isEmpty ? [Transaction(description: "", amount: 0, recurring: false)] : month.expenseList).forEach { addRow(to: expenseStack, rows: &expenseRows, transaction: $0, descriptionHint: "Expense") }
        startingField.text = formatDouble(currentAllTime.startingBalance)
        goalField.text = formatDouble(currentAllTime.targetBalance)
    }

    private func monthActions() -> [UIAction] {
        monthLabels.enumerated().map { index, label in
            UIAction(title: label, state: index == selectedMonth ? .on : .off) { [weak self] _ in
                self?.saveAllTime()
                self?.selectedMonth = index
                self?.updateMonthButton()
                self?.monthButton.menu = UIMenu(children: self?.monthActions() ?? [])
                self?.refreshRows()
            }
        }
    }

    private func yearActions() -> [UIAction] {
        stride(from: 2030, through: 2020, by: -1).map { year in
            UIAction(title: "\(year)", state: year == selectedYear ? .on : .off) { [weak self] _ in
                self?.saveAllTime()
                self?.selectedYear = year
                self?.updateYearButton()
                self?.yearButton.menu = UIMenu(children: self?.yearActions() ?? [])
                self?.refreshRows()
            }
        }
    }

    private func updateMonthButton() {
        monthButton.setDropdownTitle(monthLabels[selectedMonth])
    }

    private func updateYearButton() {
        yearButton.setDropdownTitle("\(selectedYear)")
    }

    @objc private func addIncomeRow() {
        addRow(to: incomeStack, rows: &incomeRows, transaction: Transaction(description: "", amount: 0, recurring: false), descriptionHint: "Source", focusDescription: true)
    }

    @objc private func addExpenseRow() {
        addRow(to: expenseStack, rows: &expenseRows, transaction: Transaction(description: "", amount: 0, recurring: false), descriptionHint: "Expense", focusDescription: true)
    }

    private func saveAllTime() {
        var month = currentAllTime.selectedMonth(year: selectedYear, month: selectedMonth)
        month.setIncomeList(readRows(incomeRows))
        month.setExpenseList(readRows(expenseRows))
        currentAllTime.setSelectedMonth(year: selectedYear, month: selectedMonth, value: month)
        currentAllTime.startingBalance = Double(startingField.text ?? "") ?? 0
        currentAllTime.targetBalance = Double(goalField.text ?? "") ?? 0
        AppCoordinator.shared.replaceAllTime(currentAllTime)
    }

    @objc private func saveAndGoBack() {
        saveAllTime()
        AppCoordinator.shared.saveData()
        navigationController?.popViewController(animated: true)
    }

    @objc private func saveAndReturn() {
        saveAllTime()
        AppCoordinator.shared.saveData()
        navigationController?.popViewController(animated: true)
    }

    @objc private func keyboardWillChangeFrame(_ notification: Notification) {
        guard let endFrame = notification.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? CGRect else { return }
        let keyboardTop = view.convert(endFrame, from: nil).minY
        let overlap = max(0, view.bounds.maxY - keyboardTop)
        scrollView.contentInset.bottom = overlap + 20
        scrollView.verticalScrollIndicatorInsets.bottom = overlap + 20
    }

    @objc private func keyboardWillHide() {
        scrollView.contentInset.bottom = 0
        scrollView.verticalScrollIndicatorInsets.bottom = 0
    }

    private func readRows(_ rows: [(UITextField, UITextField)]) -> [Transaction] {
        rows.map {
            Transaction(
                description: $0.0.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? "",
                amount: Double($0.1.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? "") ?? 0,
                recurring: false
            )
        }
    }

    private func addRow(to stack: UIStackView, rows: inout [(UITextField, UITextField)], transaction: Transaction, descriptionHint: String, focusDescription: Bool = false) {
        let description = UITextField.transactionField(descriptionHint)
        let amount = UITextField.transactionField("$", number: true)
        description.text = transaction.description
        amount.text = transaction.amount == 0 ? "" : formatDouble(transaction.amount)
        let row = UIStackView(arrangedSubviews: [description, amount])
        row.axis = .horizontal
        row.spacing = 8
        description.widthAnchor.constraint(equalTo: row.widthAnchor, multiplier: 0.64).isActive = true
        stack.addArrangedSubview(row)
        rows.append((description, amount))
        if focusDescription {
            DispatchQueue.main.async { [weak description] in
                description?.becomeFirstResponder()
            }
        }
    }

    private func labeled(_ label: String, _ control: UIView) -> UIView {
        let title = UILabel.smallBold(label)
        let stack = UIStackView(arrangedSubviews: [title, control])
        stack.axis = .vertical
        stack.spacing = 6
        return stack
    }

    private func sectionTitle(_ text: String, color: UIColor) -> UILabel {
        let label = UILabel.smallBold(text)
        label.textColor = color
        label.font = .boldSystemFont(ofSize: 20)
        return label
    }

    private func headerRow() -> UIView {
        let left = UILabel.smallBold("Description")
        let right = UILabel.smallBold("Amount")
        let row = UIStackView(arrangedSubviews: [left, right])
        row.axis = .horizontal
        row.distribution = .equalSpacing
        return row
    }

    private func addButton(color: UIColor, action: Selector) -> UIView {
        let button = UIButton.aeroButton("+", color: color, width: 48, height: 48, radius: 24)
        button.titleLabel?.font = .boldSystemFont(ofSize: 24)
        button.addTarget(self, action: action, for: .touchUpInside)
        let wrapper = UIStackView(arrangedSubviews: [UIView(), button])
        wrapper.axis = .horizontal
        return wrapper
    }

    private func amountLine(_ labelText: String, field: UITextField) -> UIView {
        let label = UILabel.smallBold(labelText)
        label.textAlignment = .right
        label.widthAnchor.constraint(equalToConstant: 112).isActive = true
        field.widthAnchor.constraint(equalToConstant: 120).isActive = true
        let row = UIStackView(arrangedSubviews: [label, field])
        row.axis = .horizontal
        row.alignment = .center
        row.spacing = 12
        return centered(row)
    }

    private func centered(_ view: UIView) -> UIView {
        let wrapper = UIView()
        view.translatesAutoresizingMaskIntoConstraints = false
        wrapper.addSubview(view)
        NSLayoutConstraint.activate([
            view.topAnchor.constraint(equalTo: wrapper.topAnchor),
            view.bottomAnchor.constraint(equalTo: wrapper.bottomAnchor),
            view.centerXAnchor.constraint(equalTo: wrapper.centerXAnchor)
        ])
        return wrapper
    }
}

final class AnalysisViewController: AeroViewController {
    private var allTime = AppCoordinator.shared.allTimeForLoggedInUser(createIfNeeded: true)

    override func viewDidLoad() {
        super.viewDidLoad()
        addBackButton()

        guard let allTime else {
            showEmptyState()
            return
        }
        let months = chartMonths(from: allTime, limit: -1)
        guard !months.isEmpty else {
            showEmptyState()
            return
        }

        let title = UILabel.heading("Your Past 4 Months")
        let bars = BarChartView(months: chartMonths(from: allTime, limit: 4))
        let pie = PieChartView(month: months.last?.1 ?? TransactionMonth())
        let remaining = UILabel.smallBold("Away From Goal: $\(formatDouble(allTime.disposableIncome()))")
        remaining.font = .boldSystemFont(ofSize: 20)

        let scroll = UIScrollView()
        let stack = UIStackView(arrangedSubviews: [title, bars, pie, remaining])
        stack.axis = .vertical
        stack.alignment = .center
        stack.spacing = 28
        scroll.translatesAutoresizingMaskIntoConstraints = false
        stack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(scroll)
        scroll.addSubview(stack)
        NSLayoutConstraint.activate([
            scroll.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 58),
            scroll.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scroll.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scroll.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            stack.topAnchor.constraint(equalTo: scroll.contentLayoutGuide.topAnchor, constant: 12),
            stack.centerXAnchor.constraint(equalTo: scroll.frameLayoutGuide.centerXAnchor),
            stack.bottomAnchor.constraint(equalTo: scroll.contentLayoutGuide.bottomAnchor, constant: -24),
            stack.widthAnchor.constraint(equalTo: scroll.frameLayoutGuide.widthAnchor),
            bars.heightAnchor.constraint(equalToConstant: 330),
            bars.widthAnchor.constraint(equalTo: stack.widthAnchor, constant: -40),
            pie.heightAnchor.constraint(equalToConstant: 190),
            pie.widthAnchor.constraint(equalToConstant: 190)
        ])
    }

    private func showEmptyState() {
        let empty = UILabel()
        empty.text = "Add your first income or expense to unlock your financial insights."
        empty.textAlignment = .center
        empty.textColor = Aero.blue
        empty.font = .boldSystemFont(ofSize: 20)
        empty.numberOfLines = 0
        empty.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(empty)
        NSLayoutConstraint.activate([
            empty.centerXAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerXAnchor),
            empty.centerYAnchor.constraint(equalTo: view.safeAreaLayoutGuide.centerYAnchor),
            empty.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 20),
            empty.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -20)
        ])
    }

    private func chartMonths(from allTime: AllTime, limit: Int) -> [(String, TransactionMonth)] {
        var output: [(String, TransactionMonth)] = []
        for key in allTime.years.keys.sorted() {
            guard let year = allTime.years[key] else { continue }
            for index in 0..<12 where !year.months[index].isEmpty {
                let month = year.months[index]
                if month.totalIncome().isFinite || month.totalExpense().isFinite {
                    output.append((monthLabels[index], month))
                }
            }
        }
        guard limit >= 0, output.count > limit else { return output }
        return Array(output.suffix(limit))
    }

}

final class BarChartView: UIView {
    private let chartHeight: CGFloat = 250

    init(months: [(String, TransactionMonth)]) {
        super.init(frame: .zero)
        backgroundColor = .clear
        buildChart(months: months)
    }

    required init?(coder: NSCoder) { nil }

    private func buildChart(months: [(String, TransactionMonth)]) {
        let values = months.map {
            (
                label: $0.0,
                income: sanitizedAmount($0.1.totalIncome()),
                expense: sanitizedAmount($0.1.totalExpense())
            )
        }
        let maxValue = 4000.0

        let legend = UIStackView(arrangedSubviews: [
            legendItem(color: Aero.green, text: "Monthly Income"),
            legendItem(color: Aero.orange, text: "Monthly Expenses")
        ])
        legend.axis = .horizontal
        legend.alignment = .center
        legend.distribution = .fill
        legend.spacing = 18
        let legendWrapper = UIView()
        legend.translatesAutoresizingMaskIntoConstraints = false
        legendWrapper.addSubview(legend)
        NSLayoutConstraint.activate([
            legend.centerXAnchor.constraint(equalTo: legendWrapper.centerXAnchor),
            legend.topAnchor.constraint(equalTo: legendWrapper.topAnchor),
            legend.bottomAnchor.constraint(equalTo: legendWrapper.bottomAnchor)
        ])

        let columns = UIStackView()
        columns.axis = .horizontal
        columns.alignment = .bottom
        columns.distribution = .fillEqually
        columns.spacing = 10

        for value in values {
            columns.addArrangedSubview(monthColumn(label: value.label, income: value.income, expense: value.expense, maxValue: maxValue))
        }
        columns.heightAnchor.constraint(equalToConstant: chartHeight + 22).isActive = true

        let chartRow = UIStackView(arrangedSubviews: [axisLabels(maxValue: maxValue), columns])
        chartRow.axis = .horizontal
        chartRow.alignment = .bottom
        chartRow.spacing = 10

        let stack = UIStackView(arrangedSubviews: [chartRow, legendWrapper])
        stack.axis = .vertical
        stack.spacing = 14
        stack.translatesAutoresizingMaskIntoConstraints = false
        addSubview(stack)

        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: topAnchor),
            stack.leadingAnchor.constraint(equalTo: leadingAnchor),
            stack.trailingAnchor.constraint(equalTo: trailingAnchor),
            stack.bottomAnchor.constraint(equalTo: bottomAnchor)
        ])
    }

    private func monthColumn(label: String, income: Double, expense: Double, maxValue: Double) -> UIView {
        let incomeBar = bar(color: Aero.green, value: income, maxValue: maxValue)
        let expenseBar = bar(color: Aero.orange, value: expense, maxValue: maxValue)

        let barRow = UIStackView(arrangedSubviews: [incomeBar, expenseBar])
        barRow.axis = .horizontal
        barRow.alignment = .bottom
        barRow.distribution = .equalCentering
        barRow.spacing = 6
        barRow.heightAnchor.constraint(equalToConstant: chartHeight).isActive = true

        let month = UILabel.smallBold(label)
        month.textAlignment = .center
        month.font = .boldSystemFont(ofSize: 11)

        let column = UIStackView(arrangedSubviews: [barRow, month])
        column.axis = .vertical
        column.alignment = .center
        column.spacing = 8
        return column
    }

    private func bar(color: UIColor, value: Double, maxValue: Double) -> UIView {
        let wrapper = UIView()
        wrapper.widthAnchor.constraint(equalToConstant: 20).isActive = true
        let fill = UIView()
        fill.backgroundColor = color
        fill.layer.cornerRadius = 4
        fill.translatesAutoresizingMaskIntoConstraints = false
        wrapper.addSubview(fill)

        let height = max(4, min(chartHeight, chartHeight * value / maxValue))
        NSLayoutConstraint.activate([
            fill.leadingAnchor.constraint(equalTo: wrapper.leadingAnchor),
            fill.trailingAnchor.constraint(equalTo: wrapper.trailingAnchor),
            fill.bottomAnchor.constraint(equalTo: wrapper.bottomAnchor),
            fill.heightAnchor.constraint(equalToConstant: height)
        ])

        return wrapper
    }

    private func axisLabels(maxValue: Double) -> UIView {
        let stack = UIStackView()
        stack.axis = .vertical
        stack.alignment = .trailing
        stack.distribution = .equalSpacing
        stack.widthAnchor.constraint(equalToConstant: 38).isActive = true
        stack.heightAnchor.constraint(equalToConstant: chartHeight).isActive = true

        stride(from: maxValue, through: 1000, by: -1000).forEach { value in
            stack.addArrangedSubview(axisLabel(for: value))
        }
        stack.addArrangedSubview(axisLabel("$0"))
        return stack
    }

    private func axisLabel(for value: Double) -> UILabel {
        if value >= 1000 {
            let shortValue = value / 1000
            let text = shortValue.truncatingRemainder(dividingBy: 1) == 0
                ? "\(Int(shortValue))K"
                : String(format: "%.1fK", shortValue)
            return axisLabel(text)
        }
        return axisLabel("\(Int(value))")
    }

    private func axisLabel(_ text: String) -> UILabel {
        let label = UILabel()
        label.text = text
        label.textColor = Aero.blue
        label.font = .boldSystemFont(ofSize: 11)
        label.textAlignment = .right
        return label
    }

    private func legendItem(color: UIColor, text: String) -> UIView {
        let dot = UIView()
        dot.backgroundColor = color
        dot.layer.cornerRadius = 5
        dot.widthAnchor.constraint(equalToConstant: 10).isActive = true
        dot.heightAnchor.constraint(equalToConstant: 10).isActive = true

        let label = UILabel.smallBold(text)
        label.textColor = Aero.blue
        label.font = .boldSystemFont(ofSize: 12)

        let stack = UIStackView(arrangedSubviews: [dot, label])
        stack.axis = .horizontal
        stack.alignment = .center
        stack.spacing = 6
        return stack
    }

    private func sanitizedAmount(_ amount: Double) -> Double {
        amount.isFinite ? Swift.max(amount, 0) : 0
    }
}

final class PieChartView: UIView {
    private let transactions: [(Double, UIColor)]

    init(month: TransactionMonth) {
        transactions =
            month.incomeList.compactMap { $0.amount.isFinite && $0.amount > 0 ? ($0.amount, Aero.green) : nil } +
            month.expenseList.compactMap { $0.amount.isFinite && $0.amount > 0 ? ($0.amount, Aero.orange) : nil }
        super.init(frame: .zero)
        backgroundColor = .clear
    }

    required init?(coder: NSCoder) { nil }

    override func draw(_ rect: CGRect) {
        let total = transactions.reduce(0) { $0 + $1.0 }
        guard total.isFinite, total > 0 else { return }
        let center = CGPoint(x: rect.midX, y: rect.midY)
        let radius = min(rect.width, rect.height) / 2
        guard radius.isFinite, radius > 0 else { return }
        var start = -CGFloat.pi / 2
        for transaction in transactions {
            let end = start + CGFloat(transaction.0 / total) * 2 * .pi
            guard end.isFinite else { continue }
            let path = UIBezierPath()
            path.move(to: center)
            path.addArc(withCenter: center, radius: radius, startAngle: start, endAngle: end, clockwise: true)
            path.close()
            transaction.1.setFill()
            path.fill()
            start = end
        }
    }
}

private extension UIView {
    func addAeroBackground() {
        let gradient = CAGradientLayer()
        gradient.colors = [Aero.top.cgColor, Aero.middle.cgColor, Aero.bottom.cgColor]
        gradient.locations = [0, 0.5, 1]
        gradient.frame = UIScreen.main.bounds
        layer.insertSublayer(gradient, at: 0)
    }
}

private extension UIColor {
    convenience init(hex: Int) {
        self.init(red: CGFloat((hex >> 16) & 0xff) / 255, green: CGFloat((hex >> 8) & 0xff) / 255, blue: CGFloat(hex & 0xff) / 255, alpha: 1)
    }
}

private extension UILabel {
    static func heading(_ text: String) -> UILabel {
        let label = UILabel()
        label.text = text
        label.textColor = Aero.blueDark
        label.font = .boldSystemFont(ofSize: 28)
        label.textAlignment = .center
        return label
    }

    static func smallBold(_ text: String) -> UILabel {
        let label = UILabel()
        label.text = text
        label.textColor = Aero.blueDark
        label.font = .boldSystemFont(ofSize: 16)
        return label
    }
}

private extension UITextField {
    static func aeroField(_ placeholder: String, secure: Bool = false) -> UITextField {
        let field = UITextField()
        field.placeholder = placeholder
        field.isSecureTextEntry = secure
        field.textColor = Aero.blueDark
        field.font = .boldSystemFont(ofSize: 16)
        field.heightAnchor.constraint(equalToConstant: 52).isActive = true
        field.backgroundColor = UIColor.white.withAlphaComponent(0.18)
        field.layer.borderColor = Aero.hint.cgColor
        field.layer.borderWidth = 1.5
        field.layer.cornerRadius = 14
        field.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 1))
        field.leftViewMode = .always
        return field
    }

    static func transactionField(_ placeholder: String, number: Bool = false) -> UITextField {
        let field = UITextField()
        field.placeholder = placeholder
        field.keyboardType = number ? .decimalPad : .default
        field.textColor = Aero.blue
        field.font = .boldSystemFont(ofSize: 16)
        field.heightAnchor.constraint(equalToConstant: 48).isActive = true
        field.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 10, height: 1))
        field.leftViewMode = .always
        return field
    }

    static func plainAmountField() -> UITextField {
        let field = transactionField("", number: true)
        field.textColor = Aero.blueDark
        return field
    }
}

private extension UIButton {
    static func dropdownButton() -> UIButton {
        let button = UIButton(type: .system)
        button.applyDropdownStyle()
        return button
    }

    func applyDropdownStyle() {
        tintColor = Aero.blueDark
        setTitleColor(Aero.blueDark, for: .normal)
        titleLabel?.font = .boldSystemFont(ofSize: 18)
        backgroundColor = UIColor.white.withAlphaComponent(0.2)
        layer.borderColor = Aero.hint.cgColor
        layer.borderWidth = 1
        layer.cornerRadius = 12
        heightAnchor.constraint(equalToConstant: 44).isActive = true
        if #available(iOS 15.0, *) {
            var config = UIButton.Configuration.plain()
            config.image = UIImage(systemName: "chevron.down")
            config.imagePlacement = .trailing
            config.imagePadding = 8
            config.contentInsets = NSDirectionalEdgeInsets(top: 8, leading: 12, bottom: 8, trailing: 12)
            configuration = config
        }
    }

    func setDropdownTitle(_ title: String) {
        if #available(iOS 15.0, *), var config = configuration {
            config.title = title
            configuration = config
        } else {
            setTitle(title, for: .normal)
        }
    }

    static func aeroButton(_ title: String, color: UIColor, width: CGFloat, height: CGFloat, radius: CGFloat) -> UIButton {
        let button = UIButton(type: .system)
        button.setTitle(title, for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .boldSystemFont(ofSize: 16)
        button.backgroundColor = color
        button.layer.cornerRadius = radius
        button.layer.shadowColor = UIColor.black.cgColor
        button.layer.shadowOpacity = 0.18
        button.layer.shadowRadius = 5
        button.layer.shadowOffset = CGSize(width: 0, height: 3)
        button.widthAnchor.constraint(equalToConstant: width).isActive = true
        button.heightAnchor.constraint(equalToConstant: height).isActive = true
        return button
    }
}
