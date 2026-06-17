package com.veylone.reviews.dto;

import java.time.LocalDateTime;

public class ReviewResponse {

    private Long id;
    private String name;
    private String country;
    private String flag;
    private int rating;
    private String text;
    private String date;
    private LocalDateTime createdAt;
    private boolean approved;

    public ReviewResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
}
