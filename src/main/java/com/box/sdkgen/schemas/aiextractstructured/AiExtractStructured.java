package com.box.sdkgen.schemas.aiextractstructured;

import com.box.sdkgen.internal.NullableFieldTracker;
import com.box.sdkgen.internal.SerializableObject;
import com.box.sdkgen.schemas.aiagentextractstructured.AiAgentExtractStructured;
import com.box.sdkgen.schemas.aiagentreference.AiAgentReference;
import com.box.sdkgen.schemas.aiextractstructuredagent.AiExtractStructuredAgent;
import com.box.sdkgen.schemas.aiitembase.AiItemBase;
import com.box.sdkgen.schemas.aitaxonomysource.AiTaxonomySource;
import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;

/** AI Extract Structured Request object. */
@JsonFilter("nullablePropertyFilter")
public class AiExtractStructured extends SerializableObject {

  /** The items to be processed by the LLM. Currently you can use files only. */
  protected final List<AiItemBase> items;

  /**
   * The metadata template containing the fields to extract. For your request to work, you must
   * provide either `metadata_template` or `fields`, but not both.
   */
  @JsonProperty("metadata_template")
  protected AiExtractStructuredMetadataTemplateField metadataTemplate;

  /**
   * The fields to be extracted from the provided items. For your request to work, you must provide
   * either `metadata_template` or `fields`, but not both.
   */
  protected List<AiExtractStructuredFieldsField> fields;

  @JsonProperty("ai_agent")
  protected AiExtractStructuredAgent aiAgent;

  /**
   * A flag to indicate whether confidence scores for every extracted field should be returned.
   * Estimates the likelihood that an extracted metadata field value is accurate and correct.
   * Displays a numerical and categorical confidence score to help users and automated systems
   * quickly determine extraction reliability.
   *
   * <p>Confidence scores are supported only for Gemini models. If you use `ai_agent` to override
   * the model, choose a Gemini model to receive confidence scores.
   */
  @JsonProperty("include_confidence_score")
  protected Boolean includeConfidenceScore;

  /**
   * A flag to indicate whether references for every extracted field should be returned. References
   * and bounding boxes show where the agent extracted the metadata from. They help you check for
   * accuracy and fix any mistakes. References are short, exact quotes from the original document
   * used to verify results. Bounding boxes highlight the specific areas on the page where that text
   * is found.
   */
  @JsonProperty("include_reference")
  protected Boolean includeReference;

  /**
   * The taxonomy sources to be used for the structured extraction. They can either be an existing
   * file or a taxonomy. For your request to work, `fields` must also be provided.
   * `taxonomy_sources` is not supported with `metadata_template`.
   */
  @JsonProperty("taxonomy_sources")
  protected List<AiTaxonomySource> taxonomySources;

  public AiExtractStructured(@JsonProperty("items") List<AiItemBase> items) {
    super();
    this.items = items;
  }

  protected AiExtractStructured(Builder builder) {
    super();
    this.items = builder.items;
    this.metadataTemplate = builder.metadataTemplate;
    this.fields = builder.fields;
    this.aiAgent = builder.aiAgent;
    this.includeConfidenceScore = builder.includeConfidenceScore;
    this.includeReference = builder.includeReference;
    this.taxonomySources = builder.taxonomySources;
    markNullableFieldsAsSet(builder.getExplicitlySetNullableFields());
  }

  public List<AiItemBase> getItems() {
    return items;
  }

  public AiExtractStructuredMetadataTemplateField getMetadataTemplate() {
    return metadataTemplate;
  }

  public List<AiExtractStructuredFieldsField> getFields() {
    return fields;
  }

  public AiExtractStructuredAgent getAiAgent() {
    return aiAgent;
  }

  public Boolean getIncludeConfidenceScore() {
    return includeConfidenceScore;
  }

  public Boolean getIncludeReference() {
    return includeReference;
  }

  public List<AiTaxonomySource> getTaxonomySources() {
    return taxonomySources;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    AiExtractStructured casted = (AiExtractStructured) o;
    return Objects.equals(items, casted.items)
        && Objects.equals(metadataTemplate, casted.metadataTemplate)
        && Objects.equals(fields, casted.fields)
        && Objects.equals(aiAgent, casted.aiAgent)
        && Objects.equals(includeConfidenceScore, casted.includeConfidenceScore)
        && Objects.equals(includeReference, casted.includeReference)
        && Objects.equals(taxonomySources, casted.taxonomySources);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        items,
        metadataTemplate,
        fields,
        aiAgent,
        includeConfidenceScore,
        includeReference,
        taxonomySources);
  }

  @Override
  public String toString() {
    return "AiExtractStructured{"
        + "items='"
        + items
        + '\''
        + ", "
        + "metadataTemplate='"
        + metadataTemplate
        + '\''
        + ", "
        + "fields='"
        + fields
        + '\''
        + ", "
        + "aiAgent='"
        + aiAgent
        + '\''
        + ", "
        + "includeConfidenceScore='"
        + includeConfidenceScore
        + '\''
        + ", "
        + "includeReference='"
        + includeReference
        + '\''
        + ", "
        + "taxonomySources='"
        + taxonomySources
        + '\''
        + "}";
  }

  public static class Builder extends NullableFieldTracker {

    protected final List<AiItemBase> items;

    protected AiExtractStructuredMetadataTemplateField metadataTemplate;

    protected List<AiExtractStructuredFieldsField> fields;

    protected AiExtractStructuredAgent aiAgent;

    protected Boolean includeConfidenceScore;

    protected Boolean includeReference;

    protected List<AiTaxonomySource> taxonomySources;

    public Builder(List<AiItemBase> items) {
      super();
      this.items = items;
    }

    public Builder metadataTemplate(AiExtractStructuredMetadataTemplateField metadataTemplate) {
      this.metadataTemplate = metadataTemplate;
      return this;
    }

    public Builder fields(List<AiExtractStructuredFieldsField> fields) {
      this.fields = fields;
      return this;
    }

    public Builder aiAgent(AiAgentReference aiAgent) {
      this.aiAgent = new AiExtractStructuredAgent(aiAgent);
      return this;
    }

    public Builder aiAgent(AiAgentExtractStructured aiAgent) {
      this.aiAgent = new AiExtractStructuredAgent(aiAgent);
      return this;
    }

    public Builder aiAgent(AiExtractStructuredAgent aiAgent) {
      this.aiAgent = aiAgent;
      return this;
    }

    public Builder includeConfidenceScore(Boolean includeConfidenceScore) {
      this.includeConfidenceScore = includeConfidenceScore;
      return this;
    }

    public Builder includeReference(Boolean includeReference) {
      this.includeReference = includeReference;
      return this;
    }

    public Builder taxonomySources(List<AiTaxonomySource> taxonomySources) {
      this.taxonomySources = taxonomySources;
      return this;
    }

    public AiExtractStructured build() {
      return new AiExtractStructured(this);
    }
  }
}
