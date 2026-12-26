package com.galaxyinc.model;

public record User(int id, String username, String fullName, Role role, boolean active) {
}
