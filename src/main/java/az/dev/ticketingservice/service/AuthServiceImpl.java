package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.LoginOrganizerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterOrganizerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.LoginOrganizerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterOrganizerResponse;
import az.dev.ticketingservice.entity.Organizer;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.OrganizerRepository;
import az.dev.ticketingservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static az.dev.ticketingservice.util.Mapper.map;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrganizerRepository organizerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Override
    public RegisterCustomerResponse registerCustomer(RegisterCustomerRequest request) {
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) throw new UserException("Email already exists");

        User user =map(request);
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        user.setPasswordHash(encodedPassword);
        User registeredUser = userRepository.save(user);

        return map(registeredUser);
    }

    @Override
    public RegisterOrganizerResponse registerOrganizer(RegisterOrganizerRequest request) {
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) throw new UserException("Email already exists");

        Organizer organizer = map(request);
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        organizer.setPasswordHash(encodedPassword);
        Organizer registeredOrganizer = organizerRepository.save(organizer);

        return map(registeredOrganizer);
    }

    @Override
    public LoginCustomerResponse loginCustomer(LoginCustomerRequest request) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase()).orElseThrow(() -> new UserException("User not found"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) throw new UserException("Wrong password");

        String token = jwtService.generateToken(user);

        return map(user, token);
    }

    @Override
    public LoginOrganizerResponse loginOrganizer(LoginOrganizerRequest request) {
        Organizer organizer = organizerRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new UserException("Organizer not found"));
        if (!passwordEncoder.matches(request.getPassword(), organizer.getPasswordHash())) {
            throw new UserException("Wrong password");
        }

        String token = jwtService.generateToken(organizer);

        LoginOrganizerResponse response = new LoginOrganizerResponse();
        response.setToken(token);
        response.setEmail(organizer.getEmail());
        return response;
    }
}
