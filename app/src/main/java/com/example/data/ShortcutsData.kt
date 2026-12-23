package com.example.data

val SHORTCUT_CATEGORIES = listOf("All", "Windows", "MS Word", "MS Excel", "Tally")

// Exactly 53 computer keyboard shortcuts across Windows (14), MS Word (14), MS Excel (13), and Tally (12)
val ALL_SHORTCUTS: List<ShortcutItem> = listOf(
    // Windows (14)
    ShortcutItem(1, "Windows", listOf("Ctrl", "C"), "Copy selected item or text"),
    ShortcutItem(2, "Windows", listOf("Ctrl", "X"), "Cut selected item or text"),
    ShortcutItem(3, "Windows", listOf("Ctrl", "V"), "Paste copied or cut content"),
    ShortcutItem(4, "Windows", listOf("Ctrl", "Z"), "Undo the last action"),
    ShortcutItem(5, "Windows", listOf("Ctrl", "Y"), "Redo an undone action"),
    ShortcutItem(6, "Windows", listOf("Ctrl", "A"), "Select all items in window"),
    ShortcutItem(7, "Windows", listOf("Alt", "Tab"), "Switch between open apps"),
    ShortcutItem(8, "Windows", listOf("Alt", "F4"), "Close active window or app"),
    ShortcutItem(9, "Windows", listOf("Win", "D"), "Show or hide desktop"),
    ShortcutItem(10, "Windows", listOf("Win", "E"), "Open File Explorer"),
    ShortcutItem(11, "Windows", listOf("Win", "L"), "Lock the computer screen"),
    ShortcutItem(12, "Windows", listOf("Win", "R"), "Open Run dialog box"),
    ShortcutItem(13, "Windows", listOf("Shift", "Delete"), "Permanently delete item"),
    ShortcutItem(14, "Windows", listOf("F2"), "Rename selected file or folder"),

    // MS Word (14)
    ShortcutItem(15, "MS Word", listOf("Ctrl", "B"), "Apply or remove bold"),
    ShortcutItem(16, "MS Word", listOf("Ctrl", "I"), "Apply or remove italic"),
    ShortcutItem(17, "MS Word", listOf("Ctrl", "U"), "Apply or remove underline"),
    ShortcutItem(18, "MS Word", listOf("Ctrl", "S"), "Save current document"),
    ShortcutItem(19, "MS Word", listOf("Ctrl", "P"), "Open Print dialog"),
    ShortcutItem(20, "MS Word", listOf("Ctrl", "N"), "Create a new document"),
    ShortcutItem(21, "MS Word", listOf("Ctrl", "O"), "Open an existing document"),
    ShortcutItem(22, "MS Word", listOf("Ctrl", "F"), "Find text in document"),
    ShortcutItem(23, "MS Word", listOf("Ctrl", "H"), "Find and replace text"),
    ShortcutItem(24, "MS Word", listOf("Ctrl", "E"), "Center align paragraph"),
    ShortcutItem(25, "MS Word", listOf("Ctrl", "L"), "Left align paragraph"),
    ShortcutItem(26, "MS Word", listOf("Ctrl", "R"), "Right align paragraph"),
    ShortcutItem(27, "MS Word", listOf("Ctrl", "J"), "Justify paragraph text"),
    ShortcutItem(28, "MS Word", listOf("Ctrl", "K"), "Insert hyperlink"),

    // MS Excel (13)
    ShortcutItem(29, "MS Excel", listOf("Alt", "="), "AutoSum selected range"),
    ShortcutItem(30, "MS Excel", listOf("Ctrl", ";"), "Insert current date"),
    ShortcutItem(31, "MS Excel", listOf("Ctrl", "Shift", ":"), "Insert current time"),
    ShortcutItem(32, "MS Excel", listOf("F2"), "Edit active cell"),
    ShortcutItem(33, "MS Excel", listOf("F4"), "Toggle absolute cell reference ($)"),
    ShortcutItem(34, "MS Excel", listOf("Ctrl", "D"), "Fill down from cell above"),
    ShortcutItem(35, "MS Excel", listOf("Ctrl", "R"), "Fill right from cell left"),
    ShortcutItem(36, "MS Excel", listOf("Ctrl", "Shift", "L"), "Toggle column filters"),
    ShortcutItem(37, "MS Excel", listOf("Ctrl", "T"), "Convert range to table"),
    ShortcutItem(38, "MS Excel", listOf("Ctrl", "1"), "Open Format Cells dialog"),
    ShortcutItem(39, "MS Excel", listOf("Shift", "Space"), "Select entire row"),
    ShortcutItem(40, "MS Excel", listOf("Ctrl", "Space"), "Select entire column"),
    ShortcutItem(41, "MS Excel", listOf("Alt", "F1"), "Insert embedded chart"),

    // Tally (12)
    ShortcutItem(42, "Tally", listOf("Alt", "C"), "Create ledger or item master"),
    ShortcutItem(43, "Tally", listOf("F1"), "Select company"),
    ShortcutItem(44, "Tally", listOf("Alt", "F1"), "Shut active company"),
    ShortcutItem(45, "Tally", listOf("F2"), "Change voucher date"),
    ShortcutItem(46, "Tally", listOf("Alt", "F2"), "Change accounting period"),
    ShortcutItem(47, "Tally", listOf("F4"), "Open Contra voucher"),
    ShortcutItem(48, "Tally", listOf("F5"), "Open Payment voucher"),
    ShortcutItem(49, "Tally", listOf("F6"), "Open Receipt voucher"),
    ShortcutItem(50, "Tally", listOf("F7"), "Open Journal voucher"),
    ShortcutItem(51, "Tally", listOf("F8"), "Open Sales voucher"),
    ShortcutItem(52, "Tally", listOf("F9"), "Open Purchase voucher"),
    ShortcutItem(53, "Tally", listOf("Ctrl", "A"), "Accept and save screen")
)
