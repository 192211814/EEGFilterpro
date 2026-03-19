package com.simats.eegfilterpro;

import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing a single EEG channel.
 * It holds display settings and the latest waveform samples.
 */
public class ChannelData {
    public String label;
    public int gainUvPerMm; // 5, 10, 20 µV/mm
    public int timeScaleSec; // 1, 5, 10 seconds view
    public boolean notchOn;
    public boolean bandpassOn;
    public boolean highpassOn;
    public boolean lowpassOn;
    public boolean filteredMode; // true = filtered, false = raw
    public boolean isSelected = false;
    public List<Double> samples = new ArrayList<>();

    public ChannelData() {
        // default values
        this.gainUvPerMm = 5;
        this.timeScaleSec = 1;
        this.notchOn = true;
        this.bandpassOn = true;
        this.highpassOn = false;
        this.lowpassOn = false;
        this.filteredMode = false;
    }

    /**
     * Update the waveform samples. The list should already be trimmed to the desired length.
     */
    public void updateSamples(List<Double> newSamples) {
        this.samples = newSamples;
    }
}
