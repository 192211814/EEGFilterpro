package com.simats.eegfilterpro.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

/**
 * API request and response models for FastAPI backend communication
 */
public class ApiModels {

    // Profile Update Request — matches backend's UpdateProfileRequest model
    public static class UpdateProfileRequest {
        @SerializedName("first_name")
        public String firstName;
        
        @SerializedName("email")
        public String email;
        
        @SerializedName("phone")
        public String phone;
        
        @SerializedName("institution")
        public String institution;
        
        @SerializedName("department")
        public String department;

        public UpdateProfileRequest(String firstName, String email, String phone, String institution, String department) {
            this.firstName = firstName;
            this.email = email;
            this.phone = phone;
            this.institution = institution;
            this.department = department;
        }
    }

    // Profile Update Response
    public static class UpdateProfileResponse {
        @SerializedName("status")
        public String status;
        
        @SerializedName("message")
        public String message;
        
        @SerializedName("user")
        public User user;
    }

    // Upload Response
    public static class UploadResponse {
        @SerializedName("message")
        public String message;
        
        @SerializedName("file_id")
        public int fileId;
        
        @SerializedName("filename")
        public String filename;
        
        @SerializedName("rows")
        public int rows;
        
        @SerializedName("metadata")
        public MetadataResponse metadata;
    }

    // Metadata Response
    public static class MetadataResponse {
        @SerializedName("sampling_rate")
        public double samplingRate;
        
        @SerializedName("n_channels")
        public int nChannels;
        
        @SerializedName("channels")
        public List<String> channels;
        
        @SerializedName("duration")
        public double duration;
        
        @SerializedName("n_samples")
        public long nSamples;
    }

    // File List Response
    public static class FileListResponse {
        @SerializedName("files")
        public List<FileInfo> files;
        
        @SerializedName("count")
        public int count;
    }

    public static class FileInfo {
        @SerializedName("id")
        public int id;

        @SerializedName("filename")
        public String filename;
        
        @SerializedName("size_mb")
        public double sizeMb;

        @SerializedName("uploaded_at")
        public String uploadedAt;
    }

    // File Info Response
    public static class FileInfoResponse {
        @SerializedName("filename")
        public String filename;
        
        @SerializedName("rows")
        public int rows;
        
        @SerializedName("columns")
        public List<String> columns;
        
        @SerializedName("column_count")
        public int columnCount;
        
        @SerializedName("memory_usage_mb")
        public double memoryUsageMb;
        
        @SerializedName("dtypes")
        public Map<String, String> dtypes;
    }

    // Analysis Response
    public static class AnalysisResponse {
        @SerializedName("status")
        public String status;
        
        @SerializedName("quality_score")
        public double qualityScore;
        
        @SerializedName("file_type")
        public String fileType;
        
        @SerializedName("size_text")
        public String sizeText;
        
        @SerializedName("integrity")
        public String integrity;
        
        @SerializedName("snr_improvement")
        public double snrImprovement;
        
        @SerializedName("noise_reduction_percentage")
        public double noiseReductionPercentage;
        
        @SerializedName("message")
        public String message;
        
        @SerializedName("rows")
        public int rows;
        
        @SerializedName("columns")
        public List<String> columns;
        
        @SerializedName("summary_statistics")
        public Map<String, Map<String, Double>> summaryStatistics;
        
        @SerializedName("missing_values")
        public Map<String, Integer> missingValues;
    }
    
    // Raw Preview Response
    public static class RawPreviewResponse {
        @SerializedName("times")
        public List<Double> times;
        
        @SerializedName("data")
        public List<Double> data;
        
        @SerializedName("channel")
        public String channel;
    }

    // Multi Channel Response
    public static class MultiChannelResponse {
        @SerializedName("times")
        public List<Double> times;
        
        @SerializedName("channels")
        public Map<String, List<Double>> channels;
    }

    // Compare Response
    public static class CompareResponse {
        @SerializedName("times")
        public List<Double> times;
        
        @SerializedName("raw_data")
        public List<Double> rawData;

        @SerializedName("filtered_data")
        public List<Double> filteredData;
    }


    // FFT Response
    public static class FFTResponse {
        @SerializedName("frequencies")
        public List<Double> frequencies;
        
        @SerializedName("magnitudes")
        public List<Double> magnitudes;
    }


    // Training Request
    public static class TrainRequest {
        @SerializedName("target_column")
        public String targetColumn;
        
        @SerializedName("model_type")
        public String modelType = "random_forest";

        public TrainRequest(String targetColumn) {
            this.targetColumn = targetColumn;
        }
    }

    // Training Response
    public static class TrainingResponse {
        @SerializedName("model_type")
        public String modelType;
        
        @SerializedName("accuracy")
        public Double accuracy; // For classification
        
        @SerializedName("mean_squared_error")
        public Double meanSquaredError; // For regression
        
        @SerializedName("target")
        public String target;
        
        @SerializedName("features")
        public List<String> features;
    }

    // Filter Request
    public static class FilterRequest {
        @SerializedName("data")
        public List<Double> data;
        
        @SerializedName("filter_type")
        public String filterType; // "lowpass", "highpass", "notch"

        public FilterRequest(List<Double> data, String filterType) {
            this.data = data;
            this.filterType = filterType;
        }
    }

    // Filter Response
    public static class FilterResponse {
        @SerializedName("message")
        public String message;

        @SerializedName("preview")
        public RawPreviewResponse preview;
        
        @SerializedName("filtered_data")
        public List<Double> filteredData;
    }

    // Quality Check Request
    public static class QualityCheckRequest {
        @SerializedName("data")
        public List<Double> data;
        
        @SerializedName("sampling_rate")
        public double samplingRate = 256.0;

        public QualityCheckRequest(List<Double> data) {
            this.data = data;
        }

        public QualityCheckRequest(List<Double> data, double samplingRate) {
            this.data = data;
            this.samplingRate = samplingRate;
        }
    }

    // Quality Check Response
    public static class QualityCheckResponse {
        @SerializedName("quality")
        public String quality;
        
        @SerializedName("data_points")
        public int dataPoints;
        
        @SerializedName("mean")
        public double mean;
        
        @SerializedName("std")
        public double std;
        
        @SerializedName("min")
        public double min;
        
        @SerializedName("max")
        public double max;
    }

    // Delete Response
    public static class DeleteResponse {
        @SerializedName("message")
        public String message;
    }

    // Error Response
    public static class ErrorResponse {
        @SerializedName("detail")
        public String detail;
    }

    // Auth Models
    public static class LoginRequest {
        @SerializedName("email")
        public String email;
        
        @SerializedName("password")
        public String password;

        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    public static class RegisterRequest {
        @SerializedName("name")
        public String name;
        
        @SerializedName("email")
        public String email;
        
        @SerializedName("password")
        public String password;

        public RegisterRequest(String name, String email, String password) {
            this.name = name;
            this.email = email;
            this.password = password;
        }
    }

    public static class LoginResponse {
        @SerializedName("status")
        public String status;
        
        @SerializedName("message")
        public String message;
        
        @SerializedName("token")
        public String token;
        
        @SerializedName("user")
        public User user;
    }

    public static class RegisterResponse {
        @SerializedName("status")
        public String status;
        
        @SerializedName("message")
        public String message;
        
        @SerializedName("token")
        public String token;
        
        @SerializedName("user")
        public User user;
    }

    public static class BasicResponse {
        @SerializedName("status")
        public String status;
        
        @SerializedName("message")
        public String message;
    }

    public static class ForgotPasswordRequest {
        @SerializedName("email")
        public String email;

        public ForgotPasswordRequest(String email) {
            this.email = email;
        }
    }

    public static class VerifyOTPRequest {
        @SerializedName("email")
        public String email;
        @SerializedName("otp")
        public String otp;

        public VerifyOTPRequest(String email, String otp) {
            this.email = email;
            this.otp = otp;
        }
    }

    public static class ResetPasswordFinalRequest {
        @SerializedName("email")
        public String email;
        @SerializedName("otp")
        public String otp;
        @SerializedName("new_password")
        public String newPassword;

        public ResetPasswordFinalRequest(String email, String otp, String newPassword) {
            this.email = email;
            this.otp = otp;
            this.newPassword = newPassword;
        }
    }


    public static class User {
        @SerializedName("id")
        public int id;
        
        @SerializedName("name")
        public String name;
        
        @SerializedName("email")
        public String email;

        @SerializedName("phone")
        public String phone;

        @SerializedName("department")
        public String department;

        @SerializedName("institution")
        public String institution;

        @SerializedName("profile_image")
        public String profileImage;
    }

    // Project Models
    public static class ProjectRequest {
        @SerializedName("name")
        public String name;
        
        @SerializedName("description")
        public String description;
        
        @SerializedName("subject_id")
        public String subjectId;
        
        @SerializedName("session")
        public String session;

        public ProjectRequest(String name, String description, String subjectId, String session) {
            this.name = name;
            this.description = description;
            this.subjectId = subjectId;
            this.session = session;
        }
    }

    // Filter Parameters
    public static class FilterParams {
        @SerializedName("file_id")
        public int fileId;
        
        @SerializedName("filter_type")
        public String filterType; // 'bandpass', 'highpass', 'notch'
        
        @SerializedName("implementation")
        public String implementation; // 'FIR', 'IIR'
        
        @SerializedName("l_freq")
        public Double lFreq;
        
        @SerializedName("h_freq")
        public Double hFreq;
        
        @SerializedName("order")
        public Integer order;
        
        @SerializedName("notch_freq")
        public Double notchFreq;
        
        @SerializedName("q_factor")
        public Double qFactor;

        @SerializedName("window_type")
        public String windowType;

        @SerializedName("taps")
        public Integer taps;

        @SerializedName("topology")
        public String topology;

        @SerializedName("passband_ripple")
        public Float passbandRipple;

        @SerializedName("stopband_atten")
        public Float stopbandAtten;

        public FilterParams() {}
    }

    public static class FilterPreviewResponse {
        @SerializedName("freqs")
        public List<Double> freqs;

        @SerializedName("magnitude")
        public List<Double> magnitude;

        @SerializedName("phase")
        public List<Double> phase;
    }

    public static class ProjectResponse {
        @SerializedName("status")
        public String status;
        
        @SerializedName("message")
        public String message;
        
        @SerializedName("project_id")
        public int projectId;
    }

    public static class QualityResponse {
        @SerializedName("average_score")
        public double averageScore;
        @SerializedName("channels")
        public Map<String, ChannelLevel> channels;
    }

    public static class ChannelLevel {
        @SerializedName("status")
        public String status;
        @SerializedName("variance")
        public double variance;
        @SerializedName("p2p")
        public double p2p;
    }

    // List Projects Response
    public static class ProjectListResponse {
        @SerializedName("projects")
        public List<ProjectInfo> projects;
    }

    public static class ProjectInfo {
        @SerializedName("id")
        public int id;
        
        @SerializedName("name")
        public String name;
        
        @SerializedName("description")
        public String description;
        
        @SerializedName("subject_id")
        public String subjectId;
        
        @SerializedName("session")
        public String session;
        
        @SerializedName("created_at")
        public String createdAt;
    }
}

