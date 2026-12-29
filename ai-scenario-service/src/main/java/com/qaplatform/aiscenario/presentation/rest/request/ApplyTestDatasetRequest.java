package com.qaplatform.aiscenario.presentation.rest.request;

import com.qaplatform.aiscenario.domain.model.StepInputValue;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ApplyTestDatasetRequest(
        @NotEmpty List<StepInputValue> stepInputs) {}
