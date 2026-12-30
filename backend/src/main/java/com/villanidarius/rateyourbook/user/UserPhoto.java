package com.villanidarius.rateyourbook.user;

//DTO for a user's photo, imgLink is null if the user has no photo
public record UserPhoto(String imgLink) {
    public static UserPhoto from(User user) {
        return new UserPhoto(user.getImgLink());
    }
}
