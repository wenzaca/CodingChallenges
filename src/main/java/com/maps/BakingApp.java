package com.maps;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class BakingApp {

    public class Account {
        public Account(Integer value) {
            this.balance = value;
            this.userName = "";
        }

        public Account(Integer value, String userName) {
            this.balance = value;
            this.userName = userName;
        }

        public Account(Integer value, String userName, Integer interest) {
            this.balance = value;
            this.userName = userName;
            this.interest = interest;
        }

        public Account(Integer value, StringBuilder history, String userName) {
            this.balance = value;
            this.history = history.append(" ");
            this.userName = userName;
        }

        StringBuilder history = new StringBuilder();
        Integer balance = 0;
        String userName;
        boolean isFrozen = false;
        Integer interest = 0;
    }

    public class UserAccount {
        public UserAccount(Integer limit, Set<String> accounts) {
            this.limit = limit;
            this.accounts = accounts;
        }

        Integer limit = 0;
        Set<String> accounts = new HashSet<>();
    }

    /**
     * Level 1
        CREATE_ACCOUNT acc1 100     → "true"
        DEPOSIT acc1 50             → "150"
        WITHDRAW acc1 25            → "125"
        WITHDRAW acc1 200           → "INSUFFICIENT_FUNDS"
        GET_BALANCE acc1            → "125"
        GET_BALANCE nonexistent     → ""
     **/

    Map<String, Account> accounts = new HashMap<>();
    Map<String, UserAccount> userLimits = new HashMap<>();


    public String createAccount(String accName, Integer value) {
        if (accounts.containsKey(accName)) {
            return "";
        }
        accounts.put(accName, new Account(value));
        return "true";
    }

    public String createAccountForUser(String userName, String accName, Integer value) {
        return createAccountForUserWithInterest(userName, accName, value, 0);
    }

    public String deposit(String accName, Integer value) {
        if (!accounts.containsKey(accName)) {
            return "Account does not exists";
        }
        if (accounts.get(accName).isFrozen) {
            return "Account is frozen";
        }
        accounts.computeIfPresent(accName, (k, v) -> {
            v.history.append("Deposit " + value);
            return new Account(v.balance += value, v.history, v.userName);
        });
        return accounts.get(accName).balance.toString();
    }

    public String withdraw(String accName, Integer value) {
        if (!accounts.containsKey(accName)) {
            return "Account does not exists";
        }
        if (accounts.get(accName).isFrozen) {
            return "Account is frozen";
        }
        if (accounts.get(accName).balance < value) {
            return "INSUFFICIENT_FUNDS";
        }
        accounts.computeIfPresent(accName, (k, v) -> {
            v.history.append("Withdraw " + value);
            return new Account(v.balance -= value, v.history, v.userName);
        });
        return accounts.get(accName).balance.toString();
    }

    public String getBalance(String accName) {
        if (!accounts.containsKey(accName)) {
            return "Account does not exists";
        }
        return accounts.get(accName).balance.toString();
    }

    /**
     * Level 2
     * CREATE_ACCOUNT acc1 100     → "true"
     * CREATE_ACCOUNT acc2 200     → "true"
     * DEPOSIT acc1 50             → "150"
     * WITHDRAW acc2 100           → "100"
     * GET_TRANSACTION_HISTORY acc1                → "DEPOSIT(50)"
     * FIND_ACCOUNTS_BY_BALANCE_RANGE 90 160      → "acc1(150), acc2(100)"
     */

    public String getTransactionHistory(String accName) {
        if (!accounts.containsKey(accName)) {
            return "Account does not exists";
        }
        return accounts.get(accName).history.toString();
    }

    public String findAccountByBalanceRange(Integer min, Integer max) {
        return accounts.entrySet().stream().filter(account -> account.getValue().balance >= min && account.getValue().balance <= max)
                .map((account) -> account.getKey() + ": " + account.getValue().balance).collect(Collectors.toSet()).toString();
    }

    /**
     * CREATE_USER user1 3         → "true"
     * CREATE_USER user2 2         → "true"
     * CREATE_ACCOUNT_FOR user1 acc1 100    → "2"  # 2 slots remaining
     * CREATE_ACCOUNT_FOR user1 acc2 200    → "1"  # 1 slot remaining
     * CREATE_ACCOUNT_FOR user2 acc3 150    → "1"
     * TRANSFER acc1 acc3 50       → "true"
     * GET_USER_TOTAL_BALANCE user1          → "250"  # acc1(50) + acc2(200)
     * GET_BALANCE acc3            → "200"   # 150 + 50 from transfer
     *
     */

    public String createUser(String userName, Integer accountLimit) {
        if (userLimits.containsKey(userName)) {
            return "false";
        }
        else {
            userLimits.put(userName, new UserAccount(accountLimit, new HashSet<>()));
            return "true";
        }
    }

    public String getUserTotalBalance(String userName) {
        if (!userLimits.containsKey(userName)) {
            return "";
        }
        else {
            int totalBalance = 0;
            for (String account : userLimits.get(userName).accounts) {
                totalBalance += accounts.get(account).balance;
            }
            return String.valueOf(totalBalance);
        }
    }

    public String transfer(String origin, String target, Integer value) {
        if (!accounts.containsKey(origin) || !accounts.containsKey(target)) {
            return "";
        }
        if (accounts.get(origin).isFrozen ||accounts.get(target).isFrozen) {
            return "Account is frozen";
        }
        if (accounts.get(origin).balance < value) {
            return "INSUFFICIENT_FUNDS";
        }
        accounts.get(origin).balance -= value;
        accounts.get(target).balance += value;
        return "true";

    }

    /**
     * CREATE_USER user1 5                           → "true"
     * CREATE_ACCOUNT_FOR user1 acc1 100            → "4"
     * CREATE_SAVINGS_ACCOUNT_FOR user1 acc2 1000 5 → "3"  # 5% interest
     * FREEZE_ACCOUNT acc1                           → "true"
     * DEPOSIT acc1 50                               → ""    # frozen, no operation allowed
     * CALCULATE_INTEREST acc2                       → "1050" # 1000 + 5% = 1050
     * GET_FROZEN_ACCOUNTS                           → "acc1"
     * UNFREEZE_ACCOUNT acc1                         → "true"
     * DEPOSIT acc1 50                               → "150"  # now works
     */

    public String freezeAccount(String accountId) {
        if (!accounts.containsKey(accountId)) {
            return "false";
        } else {
            accounts.computeIfPresent(accountId, (k, v) -> {
                Account account = new Account(v.balance, v.history, v.userName);
                account.isFrozen = true;
                return account;
            });
            return "true";
        }
    }

    public String unfreezeAccount(String accountId) {
        if (!accounts.containsKey(accountId)) {
            return "false";
        } else {
            accounts.computeIfPresent(accountId, (k, v) -> {
                return new Account(v.balance, v.history, v.userName);
            });
            return "true";
        }
    }

    public String getFrozenAccount() {
        return accounts.keySet().stream().filter(accountId -> accounts.get(accountId).isFrozen)
                .collect(Collectors.toSet()).toString();
    }

    public String createAccountForUserWithInterest(String userName, String accName, Integer value, Integer interest) {
        if (accounts.containsKey(accName) || (userLimits.containsKey(userName) && userLimits.get(userName).limit == 0)) {
            return "";
        }
        accounts.compute(accName, (k, v) -> {
            userLimits.computeIfPresent(userName, (key, val) -> {
                val.accounts.add(accName);
                return new UserAccount(--val.limit, val.accounts);
            });
            return new Account(value, userName, interest);
        });
        return userLimits.get(userName).limit.toString();
    }

    public String calculateInterest(String accountId) {
        if (!accounts.containsKey(accountId) ) {
            return "Account not found";
        }
        return String.valueOf(accounts.get(accountId).balance + (accounts.get(accountId).balance * Math.max(accounts.get(accountId).interest, 1)/100));
    }

    public static void main(String[] args) {
        new BakingApp().test();
    }

    public void test()
    {
        // Level 1
        System.out.println(this.createAccount("acc1", 100));
        System.out.println(this.deposit("acc1", 50));
        System.out.println(this.withdraw("acc1", 25));
        System.out.println(this.withdraw("acc1", 200));
        System.out.println(this.getBalance("acc1"));
        System.out.println(this.getBalance("nonexistent"));

        this.accounts = new HashMap<>();
        System.out.println();
        System.out.println("-------------");
        System.out.println();

        // Level 2
        System.out.println(this.createAccount("acc1", 100));
        System.out.println(this.createAccount("acc2", 200));
        System.out.println(this.deposit("acc1", 50));
        System.out.println(this.withdraw("acc2", 100));
        System.out.println(this.getTransactionHistory("acc1"));
        System.out.println(this.findAccountByBalanceRange(90, 160));

        this.accounts = new HashMap<>();
        System.out.println();
        System.out.println("-------------");
        System.out.println();


        System.out.println(this.createUser("user1", 3));
        System.out.println(this.createUser("user2", 2));
        System.out.println(this.createAccountForUser("user1", "acc1", 100));
        System.out.println(this.createAccountForUser("user1", "acc2", 200));
        System.out.println(this.createAccountForUser("user2", "acc3", 150));
        System.out.println(this.transfer("acc1", "acc3", 50));
        System.out.println(this.getUserTotalBalance("user1"));
        System.out.println(this.getBalance("acc3"));

        this.accounts = new HashMap<>();
        this.userLimits = new HashMap<>();
        System.out.println();
        System.out.println("-------------");
        System.out.println();

        System.out.println(this.createUser("user1", 5));
        System.out.println(this.createAccountForUser("user1", "acc1", 100));
        System.out.println(this.createAccountForUserWithInterest("user1", "acc2", 1000, 5));
        System.out.println(this.freezeAccount("acc1"));
        System.out.println(this.deposit("acc1", 50));
        System.out.println(this.calculateInterest("acc2"));
        System.out.println(this.getFrozenAccount());
        System.out.println(this.unfreezeAccount("acc1"));
        System.out.println(this.deposit("acc1", 50));
    }
}
