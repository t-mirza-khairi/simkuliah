package com.absensi.simkuliahbackend.model.entity;

import com.absensi.simkuliahbackend.model.enums.UserRoles;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "users")
public class User extends BaseEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    @Email
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String identifierNumber;

    @Column(nullable = false, unique = true)
    private BigInteger phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRoles roles;

    private boolean isActive;

    private boolean isTemporaryPassword;

    @Column(unique = true)
    private String activationToken;

    private LocalDateTime activationTokenExpiresAt;

    @Column(unique = true)
    private String passwordResetToken;

    private LocalDateTime passwordResetTokenExpiresAt;

    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "user")
    private List<RefreshToken> refreshTokens;

    @OneToMany(mappedBy = "lecturer")
    private List<CourseClass> courseClass;

    @OneToMany(mappedBy = "student")
    private List<Enrollment> courseClasses;

    @OneToMany(mappedBy = "user")
    private List<AttendanceRecord> attendanceRecords;

    @OneToMany(mappedBy = "user")
    private List<AttendanceRecordLog> attendanceRecordLog;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(roles.name()));
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.identifierNumber;
    }
}
