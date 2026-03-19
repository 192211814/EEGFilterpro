package com.simats.eegfilterpro;

public class ChannelQuality {
    private String channelNumber;
    private Quality quality;

    public ChannelQuality(String channelNumber, Quality quality) {
        this.channelNumber = channelNumber;
        this.quality = quality;
    }

    public String getChannelNumber() {
        return channelNumber;
    }

    public Quality getQuality() {
        return quality;
    }

    public enum Quality {
        GOOD,
        MODERATE,
        SEVERE
    }
}