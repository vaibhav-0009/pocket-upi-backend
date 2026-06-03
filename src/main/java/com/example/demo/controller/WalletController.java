package com.example.demo.controller;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.User;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.TransferRequest;
import java.time.LocalDateTime;
import java.util.List;
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/balance/{email}")
    public Object getBalance(
            @PathVariable String email
    ) {

        User user =
                userRepository.findByEmail(email);

        if(user == null){
            return "User Not Found";
        }

        return user.getBalance();
    }

    @PostMapping("/add-money/{email}/{amount}")
    public String addMoney(
            @PathVariable String email,
            @PathVariable Double amount
    ){

        User user =
                userRepository.findByEmail(email);

        if(user == null){
            return "User Not Found";
        }

        user.setBalance(
                user.getBalance() + amount
        );

        userRepository.save(user);

        return "Money Added";
    }

    @PostMapping("/transfer")
    public String transfer(
            @RequestBody TransferRequest request
    ){

        User sender =
                userRepository.findByEmail(
                        request.getSenderEmail()
                );

        User receiver =
                userRepository.findByEmail(
                        request.getReceiverEmail()
                );

        if(sender == null || receiver == null){
            return "User Not Found";
        }

        boolean match =
                passwordEncoder.matches(
                        request.getPassword(),
                        sender.getPassword()
                );

        if(!match){
            return "Invalid Password";
        }

        if(sender.getBalance()
                < request.getAmount()){

            return "Insufficient Balance";
        }

        sender.setBalance(
                sender.getBalance()
                        - request.getAmount()
        );

        receiver.setBalance(
                receiver.getBalance()
                        + request.getAmount()
        );

        userRepository.save(sender);
        userRepository.save(receiver);

        Transaction t =
                new Transaction();

        t.setSenderEmail(
                sender.getEmail()
        );

        t.setReceiverEmail(
                receiver.getEmail()
        );

        t.setAmount(
                request.getAmount()
        );

        t.setStatus("SUCCESS");

        t.setCreatedAt(
                java.time.LocalDateTime.now()
        );

        transactionRepository.save(t);

        return "Transfer Successful";
    }

    @GetMapping("/history/{email}")
    public List<Transaction> history(
            @PathVariable String email
    ){

        return transactionRepository
                .findBySenderEmailOrReceiverEmailOrderByCreatedAtDesc(
                        email,
                        email
                );
    }
}