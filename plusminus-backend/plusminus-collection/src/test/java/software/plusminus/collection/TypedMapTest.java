package software.plusminus.collection;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class TypedMapTest {

    private TypedMap<String> typedMap = new TypedMap<>(this::forName);

    @Test
    void put() {
        doStringsPut();
        assertThat(typedMap.size()).isEqualTo(4);
        assertThat(typedMap.get(String.class))
                .containsExactly(String.class.getName(), String.class.getName() + " ");
    }

    @Test
    void streamUp() {
        doStringsPut();
        assertThat(typedMap.streamUp(CharSequence.class))
                .containsExactly(Object.class.getName(), CharSequence.class.getName());
        assertThat(typedMap.streamUp(TestCharSequence.class))
                .containsExactly(Object.class.getName(), CharSequence.class.getName());
        assertThat(typedMap.streamUp(mock(TestCharSequence.class)))
                .containsExactly(Object.class.getName(), CharSequence.class.getName());
        assertThat(typedMap.streamUp(String.class))
                .containsExactly(String.class.getName(), String.class.getName() + " ",
                        Object.class.getName(), CharSequence.class.getName());
        assertThat(typedMap.streamUp("some string"))
                .containsExactly(String.class.getName(), String.class.getName() + " ",
                        Object.class.getName(), CharSequence.class.getName());
        assertThat(typedMap.streamUp(Integer.class))
                .containsExactly(Object.class.getName());
        assertThat(typedMap.streamUp(42))
                .containsExactly(Object.class.getName());
    }

    @Test
    void streamDown() {
        doStringsPut();
        assertThat(typedMap.streamDown(CharSequence.class))
                .containsExactly(String.class.getName(), String.class.getName() + " ",
                        CharSequence.class.getName());
        assertThat(typedMap.streamDown("some string"))
                .containsExactly(String.class.getName(), String.class.getName() + " ");
        assertThat(typedMap.streamDown(Integer.class))
                .isEmpty();
        assertThat(typedMap.streamDown(1))
                .isEmpty();
    }

    private void doStringsPut() {
        typedMap.put(String.class.getName());
        typedMap.put(String.class.getName() + " ");
        typedMap.put(Object.class.getName());
        typedMap.put(CharSequence.class.getName());
    }

    private Class<?> forName(String string) {
        try {
            return Class.forName(string.trim());
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException(string);
        }
    }

    private abstract static class TestCharSequence implements CharSequence {
    }
}
