package be.winx.lms_backend.codelab.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CodelabTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void update_withBlankUrl_storesNoUrl(String blankUrl) {
        Codelab codelab = new Codelab("Create a class", "Learn how to create a class.", "https://example.com");

        codelab.update("Create a class", "Learn how to create a class.", blankUrl);

        assertThat(codelab.getUrl()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructor_withBlankUrl_storesNoUrl(String blankUrl) {
        Codelab codelab = new Codelab("Create a class", "Learn how to create a class.", blankUrl);

        assertThat(codelab.getUrl()).isNull();
    }
}
