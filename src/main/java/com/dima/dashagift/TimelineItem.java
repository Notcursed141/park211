package com.dima.dashagift;

public record TimelineItem(String date, String text) {

    public String getDate() {
        return date;
    }

    public String getText() {
        return text;
    }
}
