package com.psi.Bijuli_Workspace.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.model.PrinterSettings;
import com.psi.Bijuli_Workspace.repository.PrinterSettingsRepository;

@ExtendWith(MockitoExtension.class)
class PrinterSettingsServiceTest {

    @Mock private PrinterSettingsRepository repository;
    @InjectMocks private PrinterSettingsService service;

    private final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest
    @ValueSource(strings = { "classic", "a5-compact", "a5-detailed" })
    void selectedTemplateSurvivesPutAndResponseSerialization(String templateId) throws Exception {
        String request = """
                {"activeProfileId":"default","profiles":[{"id":"default","name":"Default",
                "settings":{"printerName":"Office printer","paperSize":"A4","copies":2,
                "receiptTemplateId":"%s"}}]}
                """.formatted(templateId);
        PrinterSettings submitted = mapper.readValue(request, PrinterSettings.class);
        when(repository.save(any(PrinterSettings.class))).thenAnswer(call -> call.getArgument(0));

        PrinterSettings saved = service.saveSettings(submitted);

        ArgumentCaptor<PrinterSettings> stored = ArgumentCaptor.forClass(PrinterSettings.class);
        verify(repository).save(stored.capture());
        assertThat(stored.getValue().getProfiles().get(0).getSettings().getReceiptTemplateId()).isEqualTo(templateId);
        JsonNode response = mapper.readTree(mapper.writeValueAsString(saved));
        JsonNode settings = response.path("profiles").get(0).path("settings");
        assertThat(settings.path("receiptTemplateId").asText()).isEqualTo(templateId);
        assertThat(settings.path("printerName").asText()).isEqualTo("Office printer");
        assertThat(settings.path("copies").asInt()).isEqualTo(2);
    }

    @Test
    void olderSavedProfileDefaultsToClassicOnGet() throws Exception {
        PrinterSettings older = mapper.readValue("""
                {"activeProfileId":"default","profiles":[{"id":"default","name":"Default",
                "settings":{"paperSize":"Custom","customWidthMm":80,"customHeightMm":200}}]}
                """, PrinterSettings.class);
        when(repository.findById(1L)).thenReturn(Optional.of(older));

        JsonNode response = mapper.readTree(mapper.writeValueAsString(service.getSettings()));
        JsonNode settings = response.path("profiles").get(0).path("settings");
        assertThat(settings.path("receiptTemplateId").asText()).isEqualTo("classic");
        assertThat(settings.path("paperSize").asText()).isEqualTo("Custom");
    }

    @Test
    void unsupportedTemplateIsRejected() {
        PrinterSettings submitted = PrinterSettings.defaults();
        submitted.getProfiles().get(0).getSettings().setReceiptTemplateId("unknown");

        assertThatThrownBy(() -> service.saveSettings(submitted))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("receiptTemplateId");
    }
}
