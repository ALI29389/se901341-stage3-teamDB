import dao.PitchDAO;
import model.Pitch;

import java.util.ArrayList;
import java.util.List;

// fake Pitches table in memory
public class FakePitchDAO extends PitchDAO {

    private List<Pitch> pitches = new ArrayList<>();
    private int nextId = 1;

    @Override
    public List<Pitch> getAll() {
        return new ArrayList<>(pitches);
    }

    @Override
    public List<Pitch> getByType(String type) {
        List<Pitch> list = new ArrayList<>();
        for (Pitch p : pitches) {
            if (p.getPitchType().equals(type)) {
                list.add(p);
            }
        }
        return list;
    }

    @Override
    public Pitch getById(int pitchId) {
        for (Pitch p : pitches) {
            if (p.getPitchId() == pitchId) {
                return p;
            }
        }
        return null;
    }

    @Override
    public int add(Pitch pitch) {
        Pitch copy = new Pitch(nextId, pitch.getPitchName(), pitch.getPitchType(),
                pitch.getPricePerHour(), pitch.getStatus());
        pitches.add(copy);
        nextId++;
        return copy.getPitchId();
    }

    @Override
    public void update(Pitch pitch) {
        for (int i = 0; i < pitches.size(); i++) {
            if (pitches.get(i).getPitchId() == pitch.getPitchId()) {
                pitches.set(i, pitch);
            }
        }
    }

    @Override
    public void delete(int pitchId) {
        pitches.removeIf(p -> p.getPitchId() == pitchId);
    }
}
