package com.app.book.model;

import java.util.Set;

public record User(String username, String password, Set<String> roles) {}
