package com.makers.loans.infrastructure.persistence.adapter;

import com.makers.loans.domain.model.User;
import com.makers.loans.domain.port.out.UserRepositoryPort;
import com.makers.loans.infrastructure.persistence.entity.UserJpaEntity;
import com.makers.loans.infrastructure.persistence.repository.SpringDataUserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaUserRepositoryAdapter implements UserRepositoryPort {
    private final SpringDataUserRepository repository;

    public JpaUserRepositoryAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        return toDomain(repository.save(toEntity(user)));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmailIgnoreCase(email).map(this::toDomain);
    }

    @Override
    public List<User> findAll() {
        return repository.findAllByOrderByCreatedAtAsc().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmailIgnoreCase(email);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    private UserJpaEntity toEntity(User user) {
        return new UserJpaEntity(user.id(), user.email(), user.fullName(), user.passwordHash(), user.role(),
                user.createdAt());
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(entity.getId(), entity.getEmail(), entity.getFullName(), entity.getPasswordHash(),
                entity.getRole(), entity.getCreatedAt());
    }
}

