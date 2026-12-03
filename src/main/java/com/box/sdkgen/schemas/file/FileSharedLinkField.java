package com.box.sdkgen.schemas.file;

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
public class FileSharedLinkField extends SerializableObject {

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
  @JsonDeserialize(using = FileSharedLinkAccessField.FileSharedLinkAccessFieldDeserializer.class)
  @JsonSerialize(using = FileSharedLinkAccessField.FileSharedLinkAccessFieldSerializer.class)
  protected final EnumWrapper<FileSharedLinkAccessField> access;

  /**
   * The effective access level for the shared link. This can be a more restrictive access level
   * than the value in the `access` field when the enterprise settings restrict the allowed access
   * levels.
   */
  @JsonDeserialize(
      using =
          FileSharedLinkEffectiveAccessField.FileSharedLinkEffectiveAccessFieldDeserializer.class)
  @JsonSerialize(
      using = FileSharedLinkEffectiveAccessField.FileSharedLinkEffectiveAccessFieldSerializer.class)
  @JsonProperty("effective_access")
  protected final EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess;

  /**
   * The effective permissions for this shared link. These result in the more restrictive
   * combination of the share link permissions and the item permissions set by the administrator,
   * the owner, and any ancestor item such as a folder.
   */
  @JsonDeserialize(
      using =
          FileSharedLinkEffectivePermissionField.FileSharedLinkEffectivePermissionFieldDeserializer
              .class)
  @JsonSerialize(
      using =
          FileSharedLinkEffectivePermissionField.FileSharedLinkEffectivePermissionFieldSerializer
              .class)
  @JsonProperty("effective_permission")
  protected final EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission;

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
  protected FileSharedLinkPermissionsField permissions;

  /** The number of times this item has been downloaded. */
  @JsonProperty("download_count")
  protected final long downloadCount;

  /** The number of times this item has been previewed. */
  @JsonProperty("preview_count")
  protected final long previewCount;

  @JsonProperty("one_time_passcode")
  protected final FileSharedLinkOneTimePasscodeField oneTimePasscode;

  public FileSharedLinkField(
      String url,
      FileSharedLinkAccessField access,
      FileSharedLinkEffectiveAccessField effectiveAccess,
      FileSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      FileSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
    this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission =
        new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public FileSharedLinkField(
      String url,
      FileSharedLinkAccessField access,
      FileSharedLinkEffectiveAccessField effectiveAccess,
      EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      FileSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
    this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission = effectivePermission;
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public FileSharedLinkField(
      String url,
      FileSharedLinkAccessField access,
      EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
      FileSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      FileSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
    this.effectiveAccess = effectiveAccess;
    this.effectivePermission =
        new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public FileSharedLinkField(
      String url,
      FileSharedLinkAccessField access,
      EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
      EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      FileSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
    this.effectiveAccess = effectiveAccess;
    this.effectivePermission = effectivePermission;
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public FileSharedLinkField(
      String url,
      EnumWrapper<FileSharedLinkAccessField> access,
      FileSharedLinkEffectiveAccessField effectiveAccess,
      FileSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      FileSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = access;
    this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission =
        new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public FileSharedLinkField(
      String url,
      EnumWrapper<FileSharedLinkAccessField> access,
      FileSharedLinkEffectiveAccessField effectiveAccess,
      EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      FileSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = access;
    this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
    this.effectivePermission = effectivePermission;
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public FileSharedLinkField(
      String url,
      EnumWrapper<FileSharedLinkAccessField> access,
      EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
      FileSharedLinkEffectivePermissionField effectivePermission,
      boolean isPasswordEnabled,
      long downloadCount,
      long previewCount,
      FileSharedLinkOneTimePasscodeField oneTimePasscode) {
    super();
    this.url = url;
    this.access = access;
    this.effectiveAccess = effectiveAccess;
    this.effectivePermission =
        new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
    this.isPasswordEnabled = isPasswordEnabled;
    this.downloadCount = downloadCount;
    this.previewCount = previewCount;
    this.oneTimePasscode = oneTimePasscode;
  }

  public FileSharedLinkField(
      @JsonProperty("url") String url,
      @JsonProperty("access") EnumWrapper<FileSharedLinkAccessField> access,
      @JsonProperty("effective_access")
          EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
      @JsonProperty("effective_permission")
          EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
      @JsonProperty("is_password_enabled") boolean isPasswordEnabled,
      @JsonProperty("download_count") long downloadCount,
      @JsonProperty("preview_count") long previewCount,
      @JsonProperty("one_time_passcode") FileSharedLinkOneTimePasscodeField oneTimePasscode) {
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

  protected FileSharedLinkField(Builder builder) {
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

  public EnumWrapper<FileSharedLinkAccessField> getAccess() {
    return access;
  }

  public EnumWrapper<FileSharedLinkEffectiveAccessField> getEffectiveAccess() {
    return effectiveAccess;
  }

  public EnumWrapper<FileSharedLinkEffectivePermissionField> getEffectivePermission() {
    return effectivePermission;
  }

  public OffsetDateTime getUnsharedAt() {
    return unsharedAt;
  }

  public boolean getIsPasswordEnabled() {
    return isPasswordEnabled;
  }

  public FileSharedLinkPermissionsField getPermissions() {
    return permissions;
  }

  public long getDownloadCount() {
    return downloadCount;
  }

  public long getPreviewCount() {
    return previewCount;
  }

  public FileSharedLinkOneTimePasscodeField getOneTimePasscode() {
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
    FileSharedLinkField casted = (FileSharedLinkField) o;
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
    return "FileSharedLinkField{"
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

    protected final EnumWrapper<FileSharedLinkAccessField> access;

    protected final EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess;

    protected final EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission;

    protected OffsetDateTime unsharedAt;

    protected final boolean isPasswordEnabled;

    protected FileSharedLinkPermissionsField permissions;

    protected final long downloadCount;

    protected final long previewCount;

    protected final FileSharedLinkOneTimePasscodeField oneTimePasscode;

    public Builder(
        String url,
        FileSharedLinkAccessField access,
        FileSharedLinkEffectiveAccessField effectiveAccess,
        FileSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
      this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission =
          new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        FileSharedLinkAccessField access,
        FileSharedLinkEffectiveAccessField effectiveAccess,
        EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
      this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission = effectivePermission;
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        FileSharedLinkAccessField access,
        EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
        FileSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
      this.effectiveAccess = effectiveAccess;
      this.effectivePermission =
          new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        FileSharedLinkAccessField access,
        EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
        EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = new EnumWrapper<FileSharedLinkAccessField>(access);
      this.effectiveAccess = effectiveAccess;
      this.effectivePermission = effectivePermission;
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<FileSharedLinkAccessField> access,
        FileSharedLinkEffectiveAccessField effectiveAccess,
        FileSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = access;
      this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission =
          new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<FileSharedLinkAccessField> access,
        FileSharedLinkEffectiveAccessField effectiveAccess,
        EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = access;
      this.effectiveAccess = new EnumWrapper<FileSharedLinkEffectiveAccessField>(effectiveAccess);
      this.effectivePermission = effectivePermission;
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<FileSharedLinkAccessField> access,
        EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
        FileSharedLinkEffectivePermissionField effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
      super();
      this.url = url;
      this.access = access;
      this.effectiveAccess = effectiveAccess;
      this.effectivePermission =
          new EnumWrapper<FileSharedLinkEffectivePermissionField>(effectivePermission);
      this.isPasswordEnabled = isPasswordEnabled;
      this.downloadCount = downloadCount;
      this.previewCount = previewCount;
      this.oneTimePasscode = oneTimePasscode;
    }

    public Builder(
        String url,
        EnumWrapper<FileSharedLinkAccessField> access,
        EnumWrapper<FileSharedLinkEffectiveAccessField> effectiveAccess,
        EnumWrapper<FileSharedLinkEffectivePermissionField> effectivePermission,
        boolean isPasswordEnabled,
        long downloadCount,
        long previewCount,
        FileSharedLinkOneTimePasscodeField oneTimePasscode) {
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

    public Builder permissions(FileSharedLinkPermissionsField permissions) {
      this.permissions = permissions;
      return this;
    }

    public FileSharedLinkField build() {
      return new FileSharedLinkField(this);
    }
  }
}
