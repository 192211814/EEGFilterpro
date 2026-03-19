package com.simats.eegfilterpro.api;

import com.simats.eegfilterpro.api.ApiModels.*;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.Map;
import java.util.List;

public interface ApiService {
    
    // Auth
    @POST("auth/register")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @Multipart
    @POST("auth/update-profile")
    Call<UpdateProfileResponse> updateProfile(
        @Part("first_name") String firstName,
        @Part("email") String email,
        @Part("phone") String phone,
        @Part("institution") String institution,
        @Part("department") String department,
        @Part okhttp3.MultipartBody.Part profile_image
    );
    
    @GET("auth/profile")
    Call<UpdateProfileResponse> getProfile();

    @POST("auth/forgot-password")
    Call<BasicResponse> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("auth/verify-otp")
    Call<BasicResponse> verifyOTP(@Body VerifyOTPRequest request);

    @POST("auth/reset-password")
    Call<BasicResponse> resetPasswordFinal(@Body ResetPasswordFinalRequest request);

    // Upload & Metadata
    @Multipart
    @POST("upload")
    Call<UploadResponse> uploadFile(
        @Part MultipartBody.Part file,
        @Query("project_id") Integer projectId
    );

    @GET("metadata")
    Call<MetadataResponse> getMetadata(@Query("file_id") int fileId);



    // Analysis & Quality
    @GET("quality")
    Call<QualityResponse> getQuality(@Query("file_id") int fileId);

    @GET("raw-preview")
    Call<RawPreviewResponse> getRawPreview(
        @Query("file_id") int fileId,
        @Query("channel") String channel
    );

    @GET("multi-channel")
    Call<MultiChannelResponse> getMultiChannel(@Query("file_id") int fileId);

    @POST("fft")
    Call<FFTResponse> getFFT(
        @Query("file_id") int fileId,
        @Query("channel") String channel
    );

    @POST("detect-interference")
    Call<Map<String, Boolean>> detectInterference(@Query("file_id") int fileId);

    @GET("analyze")
    Call<AnalysisResponse> analyzeFile(@Query("filename") String filename);

    // Filtering
    @POST("apply-filter")
    Call<FilterResponse> applyFilter(@Body FilterParams params);

    @POST("apply-filter")
    Call<FilterResponse> applyFilterOld(@Body FilterRequest request);

    @GET("filter-preview-params")
    Call<FilterPreviewResponse> getFilterPreviewParams(
        @Query("file_id") int fileId,
        @Query("filter_type") String filterType,
        @Query("implementation") String implementation,
        @Query("l_freq") float lFreq,
        @Query("h_freq") float hFreq,
        @Query("order") int order,
        @Query("window_type") String window,
        @Query("taps") int taps,
        @Query("topology") String topology,
        @Query("ripple") float ripple,
        @Query("q") float q
    );

    @GET("filtered-preview")
    Call<FilterResponse> getFilteredPreview(@Query("file_id") int fileId);

    // Final Analysis & Download
    @GET("compare")
    Call<CompareResponse> compareSignals(@Query("file_id") int fileId);

    @GET("final-analysis")
    Call<AnalysisResponse> getFinalAnalysis(@Query("file_id") int fileId);

    @GET("download")
    Call<okhttp3.ResponseBody> downloadFilteredFile(@Query("file_id") int fileId);

    // Projects
    @POST("projects")
    Call<ProjectResponse> createProject(@Body ProjectRequest request);

    @DELETE("projects/{project_id}")
    Call<ProjectResponse> deleteProject(@Path("project_id") int projectId);

    @GET("projects")
    Call<ProjectListResponse> listProjects();

    @GET("files")
    Call<FileListResponse> listFiles(@Query("project_id") Integer projectId);
}
