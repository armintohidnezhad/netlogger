package com.example.netregister.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String firstName;
    public String lastName;
    public String username;
    public String password;
    public String phone;

    // ⭐ فیلد عکس پروفایل
    public String photoUri;

    public UserEntity(
            String firstName,
            String lastName,
            String username,
            String password,
            String phone,
            String photoUri
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.photoUri = photoUri;
    }
}
