import java.util.Scanner;

public class ATM {
    private UserManager userManager;
    private User currentUser;
    private Scanner scanner;

    public ATM() {
        userManager = new UserManager();
        scanner = new Scanner(System.in);
    }

    private int validateOption(int min, int max) {
        int option;
        while (true) {
            System.out.print("Enter your option: ");
            option = scanner.nextInt();

            if (option >= min && option <= max) {
                return option;
            }
            System.out.println("Invalid number. Range: " + min + " - " + max);
        }
    }

    public void start() {
        int option;

        do {
            System.out.println("\n--- ATM SYSTEM ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");

            option = validateOption(1, 3);

            switch (option) {
                case 1:
                    if (login()) {
                        secondaryMenu();
                    }
                    break;
                case 2:
                    register();
                    break;
            }

        } while (option != 3);
    }

    private void register() {
        System.out.print("Enter ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = new User(id, username, password);
        userManager.registerUser(user);

        System.out.println("User registered successfully.");
    }

    private boolean login() {
        scanner.nextLine();

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = userManager.findUser(username);

        if (user == null) {
            System.out.println("User not found.");
            return false;
        }

        if (user.isBlocked()) {
            System.out.println("Account is blocked.");
            return false;
        }

        if (user.getPassword().equals(password)) {
            user.resetAttempts();
            currentUser = user;
            System.out.println("Welcome " + username);
            return true;
        } else {
            user.increaseAttempts();

            if (user.getFailedAttempts() >= 3) {
                user.setBlocked(true);
                System.out.println("Account blocked due to multiple failed attempts.");
            } else {
                System.out.println("Incorrect password. Attempts: " + user.getFailedAttempts());
            }
            return false;
        }
    }

    private void secondaryMenu() {
        int option;

        do {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Withdraw");
            System.out.println("2. Check balance");
            System.out.println("3. Deposit");
            System.out.println("4. View transactions");
            System.out.println("5. Exit");

            option = validateOption(1, 5);

            switch (option) {
                case 1:
                    withdraw();
                    break;
                case 2:
                    System.out.println("Current balance: $" + currentUser.getBalance());
                    break;
                case 3:
                    deposit();
                    break;
                case 4:
                    showTransactions();
                    break;
            }

        } while (option != 5);
    }

    private void withdraw() {
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        if (!currentUser.withdraw(amount)) {
            System.out.println("Invalid amount or insufficient balance.");
        } else {
            System.out.println("Withdrawal successful.");
        }
    }

    private void deposit() {
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        if (amount <= 0) {
            System.out.println("Amount must be positive.");
            return;
        }

        currentUser.deposit(amount);
        System.out.println("Deposit successful.");
    }

    private void showTransactions() {
        if (currentUser.getTransactions().isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        for (Transaction t : currentUser.getTransactions()) {
            System.out.println(t);
        }
    }
}