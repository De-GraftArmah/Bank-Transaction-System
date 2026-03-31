package com.bank.models;

import java.math.BigDecimal;

    public class Account {
        private String accountNumber;
        private int userId;
        private String accountType;
        private BigDecimal balance;

        public Account() {}

        public Account(String accountNumber, int userId, String accountType, BigDecimal balance) {
            this.accountNumber = accountNumber;
            this.userId = userId;
            this.accountType = accountType;
            this.balance = balance;
        }

        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

        public int getUserId() { return userId; }
        public void setUserId(int userId) { this.userId = userId; }

        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }

        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
}
