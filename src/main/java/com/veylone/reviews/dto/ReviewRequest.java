package com.veylone.reviews.dto;

import jakarta.validation.constraints.*;

public class ReviewRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;

    @Size(max = 100)
    private String country;

    @Size(max = 10)
    private String flag;

    @Min(1) @Max(5)
    private int rating;

    @NotBlank(message = "Review text is required")
    @Size(min = 10, max = 2000)
    private String text;

    public ReviewRequest() {}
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
}
