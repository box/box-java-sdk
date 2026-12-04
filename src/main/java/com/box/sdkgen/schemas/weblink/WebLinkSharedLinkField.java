package com.box.sdkgen.schemas.weblink;

import com.box.sdkgen.internal.Nullable;
import com.box.sdkgen.internal.NullableFieldTracker;
import com.box.sdkgen.internal.SerializableObject;
import com.box.sdkgen.internal.utils.DateTimeUtils;
import com.box.sdkgen.serialization.json.EnumWrapper;
import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.time.OffsetDateTime;
import java.util.Objects;

@JsonFilter("nullablePropertyFilter")
public class WebLinkSharedLinkField extends SerializableObject {

  /**
   * The URL that can be used to access the item on Box.
   *
   * <p>This URL will display the item in Box's preview UI where the file can be downloaded if
   * allowed.
   *
   * <p>This URL will continue to work even when a custom `vanity_url` has been set for this shared
   * link.
   */
  protected final String url;

  /**
   * A URL that can be used to download the file. This URL can be used in a browser to download the
   * file. This URL includes the file extension so that the file will be saved with the right file
   * type.
   *
   * <p>This property will be `null` for folders.
   */
  @JsonProperty("download_url")
  @Nullable
  protected String downloadUrl;

  /**
   * The "Custom URL" that can also be used to preview the item on Box. Custom URLs can only be
   * created or modified in the Box Web application.
   */
  @JsonProperty("vanity_url")
  @Nullable
  protected String vanityUrl;

  /** The custom name of a shared link, as used in the `vanity_url` field. */
  @JsonProperty("vanity_name")
  @Nullable
  protected String vanityName;

  /**
   * The access level for this shared link.
   *
   * <p>* `open` - provides access to this item to anyone with this link * `company` - only provides
   * access to this item to people the same company * `collaborators` - only provides access to this
   * item to people who are collaborators on this item
   *
   * <p>If this field is omitted when creating the shared link, the access level will be set to the
   * default access level specified by the enterprise admin.
   */
  @JsonDeserialize(
      using = WebLinkSharedLinkAccessField.WebLinkSharedLinkAccessFieldDeserializer.class)
  @JsonSerialize(using = WebLinkSharedLinkAccessField.WebLinkSharedLinkAccessFieldSerializer.class)
  protected final EnumWrapper<WebLinkSharedLinkAccessField> access;

  /**
   * The effective access level for the shared link. This can be a more restrictive access level
   * than the value in the `access` field when the enterprise settings restrict the allowed access
   * levels.
   */
  @JsonDeserialize(
      using =
          WebLinkSharedLinkEffectiveAccessField.WebLinkSharedLinkEffectiveAccessFieldDeserializer
              .class)
  @JsonSerialize(
      using =
          WebLinkSharedLinkEffectiveAccessField.WebLinkSharedLinkEffectiveAccessFieldSerializer
              .class)
  @JsonProperty("effective_access")
  protected final EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess;

  /**
   * The effective permissions for this shared link. These result in the more restrictive
   * combination of the share link permissions and the item permissions set by the administrator,
   * the owner, and any ancestor item such as a folder.
   */
  @JsonDeserialize(
      using =
          WebLinkSharedLinkEffectivePermissionField
              .WebLinkSharedLinkEffectivePermissionFieldDeserializer.class)
  @JsonSerialize(
      using =
          WebLinkSharedLinkEffectivePermissionField
              .WebLinkSharedLinkEffectivePermissionFieldSerializer.class)
  @JsonProperty("effective_permission")
  protected final EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission;

  /**
   * The date and time when this link will be unshared. This field can only be set by users with
   * paid accounts.
   */
  @JsonProperty("unshared_at")
  @JsonSerialize(using = DateTimeUtils.DateTimeSerializer.class)
  @JsonDeserialize(using = DateTimeUtils.DateTimeDeserializer.class)
  @Nullable
  protected OffsetDateTime unsharedAt;

  /** Defines if the shared link requires a password to access the item. */
  @JsonProperty("is_password_enabled")
  protected final boolean isPasswordEnabled;

  /**
   * Defines if this link allows a user to preview, edit, and download an item. These permissions
   * refer to the shared link only and do not supersede permissions applied to the item itself.
   */
  protected WebLinkSharedLinkPermissionsField permissions;

  /** The number of times this item has been downloaded. */
  @JsonProperty("download_count")
  protected final long downloadCount;

  /** The number of times this item has been previewed. */
  @JsonProperty("preview_count")
  protected final long previewCount;

  @JsonProperty("one_time_passcode")
  protected final WebLinkSharedLinkOneTimePasscodeField oneTimePasscode;

  public WebLinkSharedLinkField(
      String url,
      WebLinkSharedLinkAccessField access,
      WebLinkSharedLinkEffectiveAccessField effectiveAccess,
      WebLinkSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
    this.effectiveAccess = new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission =
        new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public WebLinkSharedLinkField(
      String url,
      WebLinkSharedLinkAccessField access,
      WebLinkSharedLinkEffectiveAccessField effectiveAccess,
      EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
    this.effectiveAccess = new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission = effectivePermission;
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public WebLinkSharedLinkField(
      String url,
      WebLinkSharedLinkAccessField access,
      EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
      WebLinkSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
    this.effectiveAccess = effectiveAccess;
    this.effectivePermission =
        new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public WebLinkSharedLinkField(
      String url,
      WebLinkSharedLinkAccessField access,
      EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
      EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
    this.effectiveAccess = effectiveAccess;
    this.effectivePermission = effectivePermission;
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public WebLinkSharedLinkField(
      String url,
      EnumWrapper<WebLinkSharedLinkAccessField> access,
      WebLinkSharedLinkEffectiveAccessField effectiveAccess,
      WebLinkSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = access;
    this.effectiveAccess = new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission =
        new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public WebLinkSharedLinkField(
      String url,
      EnumWrapper<WebLinkSharedLinkAccessField> access,
      WebLinkSharedLinkEffectiveAccessField effectiveAccess,
      EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = access;
    this.effectiveAccess = new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission = effectivePermission;
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public WebLinkSharedLinkField(
      String url,
      EnumWrapper<WebLinkSharedLinkAccessField> access,
      EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
      WebLinkSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = access;
    this.effectiveAccess = effectiveAccess;
    this.effectivePermission =
        new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public WebLinkSharedLinkField(
      @JsonProperty("url") String url,
      @JsonProperty("access") EnumWrapper<WebLinkSharedLinkAccessField> access,
      @JsonProperty("effective_access")
          EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
      @JsonProperty("effective_permission")
          EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
      @JsonProperty("is_password_enabled") boolean isPasswordEnabled,
      @JsonProperty("download_count") long downloadCount,
      @JsonProperty("preview_count") long previewCount,
      @JsonProperty("one_time_passcode") WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = access;
    this.effectiveAccess = effectiveAccess;
    this.effectivePermission = effectivePermission;
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  protected WebLinkSharedLinkField(Builder builder) {
    super();
    this.url = builder.url;
    this.downloadUrl = builder.downloadUrl;
    this.vanityUrl = builder.vanityUrl;
    this.vanityName = builder.vanityName;
    this.access = builder.access;
    this.effectiveAccess = builder.effectiveAccess;
    this.effectivePermission = builder.effectivePermission;
    this.unsharedAt = builder.unsharedAt;
    this.isPasswordEnabled = builder.isPasswordEnabled;
    this.permissions = builder.permissions;
    this.downloadCount = builder.downloadCount;
    this.previewCount = builder.previewCount;
    this.oneTimePasscode = builder.oneTimePasscode;
    markNullableFieldsAsSet(builder.getExplicitlySetNullableFields());
  }

  public String getUrl() {
    return url;
  }

  public String getDownloadUrl() {
    return downloadUrl;
  }

  public String getVanityUrl() {
    return vanityUrl;
  }

  public String getVanityName() {
    return vanityName;
  }

  public EnumWrapper<WebLinkSharedLinkAccessField> getAccess() {
    return access;
  }

  public EnumWrapper<WebLinkSharedLinkEffectiveAccessField> getEffectiveAccess() {
    return effectiveAccess;
  }

  public EnumWrapper<WebLinkSharedLinkEffectivePermissionField> getEffectivePermission() {
    return effectivePermission;
  }

  public OffsetDateTime getUnsharedAt() {
    return unsharedAt;
  }

  public boolean getIsPasswordEnabled() {
    return isPasswordEnabled;
  }

  public WebLinkSharedLinkPermissionsField getPermissions() {
    return permissions;
  }

  public long getDownloadCount() {
    return downloadCount;
  }

  public long getPreviewCount() {
    return previewCount;
  }

  public WebLinkSharedLinkOneTimePasscodeField getOneTimePasscode() {
    return oneTimePasscode;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    WebLinkSharedLinkField casted = (WebLinkSharedLinkField) o;
    return Objects.equals(url, casted.url)
        && Objects.equals(downloadUrl, casted.downloadUrl)
        && Objects.equals(vanityUrl, casted.vanityUrl)
        && Objects.equals(vanityName, casted.vanityName)
        && Objects.equals(access, casted.access)
        && Objects.equals(effectiveAccess, casted.effectiveAccess)
        && Objects.equals(effectivePermission, casted.effectivePermission)
        && Objects.equals(unsharedAt, casted.unsharedAt)
        && Objects.equals(isPasswordEnabled, casted.isPasswordEnabled)
        && Objects.equals(permissions, casted.permissions)
        && Objects.equals(downloadCount, casted.downloadCount)
        && Objects.equals(previewCount, casted.previewCount)
        && Objects.equals(oneTimePasscode, casted.oneTimePasscode);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        url,
        downloadUrl,
        vanityUrl,
        vanityName,
        access,
        effectiveAccess,
        effectivePermission,
        unsharedAt,
        isPasswordEnabled,
        permissions,
        downloadCount,
        previewCount,
        oneTimePasscode);
  }

  @Override
  public String toString() {
    return "WebLinkSharedLinkField{"
        + "url='"
        + url
        + '\''
        + ", "
        + "downloadUrl='"
        + downloadUrl
        + '\''
        + ", "
        + "vanityUrl='"
        + vanityUrl
        + '\''
        + ", "
        + "vanityName='"
        + vanityName
        + '\''
        + ", "
        + "access='"
        + access
        + '\''
        + ", "
        + "effectiveAccess='"
        + effectiveAccess
        + '\''
        + ", "
        + "effectivePermission='"
        + effectivePermission
        + '\''
        + ", "
        + "unsharedAt='"
        + unsharedAt
        + '\''
        + ", "
        + "isPasswordEnabled='"
        + isPasswordEnabled
        + '\''
        + ", "
        + "permissions='"
        + permissions
        + '\''
        + ", "
        + "downloadCount='"
        + downloadCount
        + '\''
        + ", "
        + "previewCount='"
        + previewCount
        + '\''
        + ", "
        + "oneTimePasscode='"
        + oneTimePasscode
        + '\''
        + "}";
  }

  public static class Builder extends NullableFieldTracker {

    protected final String url;

    protected String downloadUrl;

    protected String vanityUrl;

    protected String vanityName;

    protected final EnumWrapper<WebLinkSharedLinkAccessField> access;

    protected final EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess;

    protected final EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission;

    protected OffsetDateTime unsharedAt;

    protected final boolean isPasswordEnabled;

    protected WebLinkSharedLinkPermissionsField permissions;

    protected final long downloadCount;

    protected final long previewCount;

    protected final WebLinkSharedLinkOneTimePasscodeField oneTimePasscode;

    public Builder(
        String url,
        WebLinkSharedLinkAccessField access,
        WebLinkSharedLinkEffectiveAccessField effectiveAccess,
        WebLinkSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
      this.effectiveAccess =
          new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission =
          new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        WebLinkSharedLinkAccessField access,
        WebLinkSharedLinkEffectiveAccessField effectiveAccess,
        EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
      this.effectiveAccess =
          new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission = effectivePermission;
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        WebLinkSharedLinkAccessField access,
        EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
        WebLinkSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
      this.effectiveAccess = effectiveAccess;
      this.effectivePermission =
          new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        WebLinkSharedLinkAccessField access,
        EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
        EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<WebLinkSharedLinkAccessField>(access);
      this.effectiveAccess = effectiveAccess;
      this.effectivePermission = effectivePermission;
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<WebLinkSharedLinkAccessField> access,
        WebLinkSharedLinkEffectiveAccessField effectiveAccess,
        WebLinkSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = access;
      this.effectiveAccess =
          new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission =
          new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<WebLinkSharedLinkAccessField> access,
        WebLinkSharedLinkEffectiveAccessField effectiveAccess,
        EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = access;
      this.effectiveAccess =
          new EnumWrapper<WebLinkSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission = effectivePermission;
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<WebLinkSharedLinkAccessField> access,
        EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
        WebLinkSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = access;
      this.effectiveAccess = effectiveAccess;
      this.effectivePermission =
          new EnumWrapper<WebLinkSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<WebLinkSharedLinkAccessField> access,
        EnumWrapper<WebLinkSharedLinkEffectiveAccessField> effectiveAccess,
        EnumWrapper<WebLinkSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        WebLinkSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = access;
      this.effectiveAccess = effectiveAccess;
      this.effectivePermission = effectivePermission;
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder downloadUrl(String downloadUrl) {
      this.downloadUrl = downloadUrl;
      this.markNullableFieldAsSet("download_url");
      return this;
    }

    public Builder vanityUrl(String vanityUrl) {
      this.vanityUrl = vanityUrl;
      this.markNullableFieldAsSet("vanity_url");
      return this;
    }

    public Builder vanityName(String vanityName) {
      this.vanityName = vanityName;
      this.markNullableFieldAsSet("vanity_name");
      return this;
    }

    public Builder unsharedAt(OffsetDateTime unsharedAt) {
      this.unsharedAt = unsharedAt;
      this.markNullableFieldAsSet("unshared_at");
      return this;
    }

    public Builder permissions(WebLinkSharedLinkPermissionsField permissions) {
      this.permissions = permissions;
      return this;
    }

    public WebLinkSharedLinkField build() {
      return new WebLinkSharedLinkField(this);
    }
  }
}
