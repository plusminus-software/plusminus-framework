package software.plusminus.collection;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AutoMultimapTest {

    private AutoMultimap<Integer, String> autoMultimap = new AutoMultimap<>(Integer::valueOf);

    @SuppressFBWarnings("DM_STRING_CTOR")
    @Test
    void put() {
        String firstString = new String("1");
        String secondString = new String("1");
        String thirdString = new String("2");

        autoMultimap.put(firstString);
        autoMultimap.put(secondString);
        autoMultimap.put(thirdString);

        assertThat(autoMultimap.asMultimap().size()).isEqualTo(3);
        assertThat(autoMultimap.keySet()).containsExactly(1, 2);
        assertThat(autoMultimap.values()).containsExactly("1", "1", "2");
        assertThat(autoMultimap.get(1)).containsExactly("1", "1");
        assertThat(autoMultimap.get(2)).containsExactly("2");
    }
}
