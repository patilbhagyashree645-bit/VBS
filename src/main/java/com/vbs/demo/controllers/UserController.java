package com.vbs.demo.controllers;

import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoyRepo;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@CrossOrigin(origins = "*")
public class UserController{
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoyRepo historyRepo;
    @Autowired
    TransactionsRepo transactionsRepo;
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userRepo.save(user);
        return "Successfully registered";
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginDto u) {
        User user= userRepo.findByUsername(u.getUsername());
        if(user==null){
            return "User not found";
        }
        if(!user.getPassword().equals(u.getPassword())){
            return "Password Incorrect";
        }
        if(!user.getRole().equals(u.getRole())){
            return "Role Incorrect";
        }
        return String.valueOf(user.getId());
    }
    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(" User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }
    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("user not found"));
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(user.getName().equalsIgnoreCase(obj.getValue())) return"Name can not be found";
            user.setName(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("password"))
        {
            if (user.getPassword().equals(obj.getValue())) return "password cannot be found";
            user.setPassword(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("email"))
        {
            if (user.getEmail().equals(obj.getValue())) return "Email cannot be found";
            User user2 =userRepo.findByEmail(obj.getValue());
            if(user2 != null) return "Email already exists";
            user.setEmail(obj.getValue());
        }
        else
        {
            return "Invalid key";
        }
        userRepo.save(user);
        return  "Update completed successfully";
    }
    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user, @PathVariable int adminId)
    {
        History h1 = new History();
        h1.setDescription("Admin" + adminId + "create user" + user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);


        Transactions t = new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs "+ user.getBalance()+" Deposit Successful");
        t.setUserId(user.getId());
        transactionsRepo.save(t);


        return "user added successfully";
    }
    @GetMapping("/users")
    public List<User> getAllUser(@RequestParam String  sortBy, @RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase ("desc"))
        {
            sort = Sort.by (sortBy).descending();
        }

        else
        {
        sort =Sort.by (sortBy).ascending();
        }
        return userRepo.findAllByRole( "customer", sort);
    }
@GetMapping("/user/{keyword}")
public List<User> search(@PathVariable String keyword)
{
    return  userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
}
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId , @PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("user not found"));
        if (user.getBalance() > 0) {
            return "Balance should be zero";
        }
        History h1 = new History();
        h1.setDescription("Admin" + adminId + "deleted user" + user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "user deleted successfully";
    }
}

