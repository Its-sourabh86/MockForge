package com.interviewer.user.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 32)
    private String username;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "google_sub", unique = true)
    private String googleSub;

    private String name;

    @Column(name = "given_name")
    private String givenName;

    @Column(name = "picture_url")
    private String pictureUrl;

    @Column(name = "preferred_name")
    private String preferredName;

    private String phone;

    @Column(name = "phone_verified", nullable = false)
    private boolean phoneVerified = false;

    @Column(name = "signed_up", nullable = false)
    private boolean signedUp = false;

    private String college;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(name = "target_role")
    private String targetRole;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "show_on_leaderboard", nullable = false)
    private boolean showOnLeaderboard = true;

    @Column(name = "rank_name", nullable = false)
    private String rankName = "Soldier";

    @Column(nullable = false)
    private int points = 0;

    @Column(name = "at_risk", nullable = false)
    private boolean atRisk = false;

    @Column(nullable = false)
    private int credits = 0;

    @Column(name = "free_status", nullable = false)
    private String freeStatus = "available";

    @Column(name = "unlimited_until")
    private Instant unlimitedUntil;

    @Column(name = "is_admin", nullable = false)
    private boolean admin = false;

    @Column(nullable = false)
    private boolean blocked = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getGoogleSub() { return googleSub; }
    public void setGoogleSub(String googleSub) { this.googleSub = googleSub; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGivenName() { return givenName; }
    public void setGivenName(String givenName) { this.givenName = givenName; }
    public String getPictureUrl() { return pictureUrl; }
    public void setPictureUrl(String pictureUrl) { this.pictureUrl = pictureUrl; }
    public String getPreferredName() { return preferredName; }
    public void setPreferredName(String preferredName) { this.preferredName = preferredName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean isPhoneVerified() { return phoneVerified; }
    public void setPhoneVerified(boolean phoneVerified) { this.phoneVerified = phoneVerified; }
    public boolean isSignedUp() { return signedUp; }
    public void setSignedUp(boolean signedUp) { this.signedUp = signedUp; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public boolean isShowOnLeaderboard() { return showOnLeaderboard; }
    public void setShowOnLeaderboard(boolean showOnLeaderboard) { this.showOnLeaderboard = showOnLeaderboard; }
    public String getRankName() { return rankName; }
    public void setRankName(String rankName) { this.rankName = rankName; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public boolean isAtRisk() { return atRisk; }
    public void setAtRisk(boolean atRisk) { this.atRisk = atRisk; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public String getFreeStatus() { return freeStatus; }
    public void setFreeStatus(String freeStatus) { this.freeStatus = freeStatus; }
    public Instant getUnlimitedUntil() { return unlimitedUntil; }
    public void setUnlimitedUntil(Instant unlimitedUntil) { this.unlimitedUntil = unlimitedUntil; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
