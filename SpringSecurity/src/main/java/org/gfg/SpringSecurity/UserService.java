package org.gfg.SpringSecurity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JwtUtil jwtUtil;

    public void createUser(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
    }

    public String login(String username, String password){
      User user =  userRepository.findByUsername(username);
      if (user == null){
          return null;
      }
        if (passwordEncoder.matches(password,user.getPassword())){
            return jwtUtil.createToken(username);
        }
        return "Login Failed";
    }
}
