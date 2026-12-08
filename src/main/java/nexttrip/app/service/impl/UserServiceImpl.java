package nexttrip.app.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nexttrip.app.common.enums.SysError;
import nexttrip.app.domain.dto.ListUserDto;
import nexttrip.app.domain.dto.UserDetailDto;
import nexttrip.app.domain.entity.User;
import nexttrip.app.domain.mapper.ListUserMapper;
import nexttrip.app.domain.mapper.UserDetailMapper;
import nexttrip.app.domain.payload.request.CreateUserRequest;
import nexttrip.app.domain.payload.request.UpdateUserRequest;
import nexttrip.app.domain.payload.response.CreateUserResponse;
import nexttrip.app.repository.UserRepository;
import nexttrip.app.service.UserService;
import nexttrip.fw.security.jwt.UserJwtPayload;
import nexttrip.fw.utils.SecurityUtils;
import nexttrip.fw.web.rest.errors.BadRequestException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailMapper userDetailMapper;
    private final ListUserMapper listUserMapper;

    @Override
    public User getUser(String username){
        User user = this.userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException(SysError.USER_NOT_FOUND.name()));
//        if (validateUser(user.getStatus()))
        return user;
    }

    @Override
    public List<ListUserDto> getAllUsers(){
        List<User> users = this.userRepository.findAll();
        return this.listUserMapper.toDto(users);
    }

    @Override
    public CreateUserResponse createUser(CreateUserRequest request){

        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new RuntimeException("Username không được để trống");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username đã tồn tại");
        }

//        // Validate password
//        if (request.getPassword() == null || request.getPassword().length() < 8) {
//            throw new RuntimeException("Password phải có ít nhất 8 ký tự");
//        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được sử dụng");
        }

        // Validate phone
        if (request.getPhone() == null || request.getPhone().trim().isEmpty()) {
            throw new RuntimeException("Số điện thoại không được để trống");
        }

        if (userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Số điện thoại đã được sử dụng");
        }



        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setEmail(request.getEmail());
        newUser.setPhone(request.getPhone());
        newUser.setFullName(request.getFullName());
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setAvatar(request.getAvatar());

        String password = request.getPassword();
        String passwordEncoded = passwordEncoder.encode(password);
        newUser.setPassword(passwordEncoded);
        newUser = this.userRepository.save(newUser);

        return new CreateUserResponse(newUser.getId(), newUser.getUsername(), newUser.getEmail());

    }

    @Override
    public UserDetailDto getUserDetail(){
        Integer userId = SecurityUtils.getCurrentUserIdLogin();
        User user = this.userRepository.findById(userId).orElseThrow(() -> new BadRequestException(SysError.USER_NOT_FOUND.name()));
        return this.userDetailMapper.toDto(user);
    }

    @Override
    public UserDetailDto updateUser(UpdateUserRequest request){
        Integer userId = SecurityUtils.getCurrentUserIdLogin();
        User user = this.userRepository.findById(userId).orElseThrow(() -> new BadRequestException(SysError.USER_NOT_FOUND.name()));

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAvatar(request.getAvatar());

        this.userRepository.save(user);

        User updatedUser = this.userRepository.findById(userId).orElseThrow(() -> new BadRequestException(SysError.USER_NOT_FOUND.name()));

        return this.userDetailMapper.toDto(updatedUser);
    }



}
