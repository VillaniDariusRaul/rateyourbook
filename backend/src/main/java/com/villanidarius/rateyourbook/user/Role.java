package com.villanidarius.rateyourbook.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static  com.villanidarius.rateyourbook.user.Permissions.ADMIN_CREATE;
import static  com.villanidarius.rateyourbook.user.Permissions.ADMIN_DELETE;
import static  com.villanidarius.rateyourbook.user.Permissions.ADMIN_READ;
import static  com.villanidarius.rateyourbook.user.Permissions.ADMIN_UPDATE;
import static  com.villanidarius.rateyourbook.user.Permissions.MANAGER_CREATE;
import static  com.villanidarius.rateyourbook.user.Permissions.MANAGER_DELETE;
import static  com.villanidarius.rateyourbook.user.Permissions.MANAGER_READ;
import static  com.villanidarius.rateyourbook.user.Permissions.MANAGER_UPDATE;

//very simple role enum, needs extending
@RequiredArgsConstructor
public enum Role {
    //permissions for each user type
    USER(Collections.emptySet()),
    ADMIN(
            Set.of(
                    ADMIN_READ,
                    ADMIN_UPDATE,
                    ADMIN_DELETE,
                    ADMIN_CREATE,
                    MANAGER_READ,
                    MANAGER_UPDATE,
                    MANAGER_DELETE,
                    MANAGER_CREATE
            )
    ),
    MANAGER(
            Set.of(
                    MANAGER_READ,
                    MANAGER_UPDATE,
                    MANAGER_DELETE,
                    MANAGER_CREATE
            )
    );

    @Getter
    private final Set<Permissions> permissions;

    public List<SimpleGrantedAuthority> getAuthorities() {
        var authorities = getPermissions()
                .stream() //goes through permission one by one
                //get the string value from Pemissions enum and wraps them as SimpleGrantedAuth
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(Collectors.toList()); //gets the results into as a list
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));// adds the role itself with role prefix
        return authorities;
    }
}