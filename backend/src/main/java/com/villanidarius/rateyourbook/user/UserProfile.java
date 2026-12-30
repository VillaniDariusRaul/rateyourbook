package com.villanidarius.rateyourbook.user;

//DTO for a user's public profile: never expose the email, password or role here
public record UserProfile(
        String username,
        String imgLink
) {
    public static UserProfile from(User user) {
        return new UserProfile(user.getUsername(), user.getImgLink());
    }
}
