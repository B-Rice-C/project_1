package com.banking.dao;

import com.banking.model.Account;
import java.util.List;

public interface AccountDao {
    Account selectAccount(int id);
    List<Account> selectAllAccounts();
    boolean insertAccount(Account account);
    boolean updateAccount(Account account);
    
}