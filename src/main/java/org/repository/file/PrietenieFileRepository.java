package org.repository.file;

import org.domain.Prietenie;
import org.domain.Tuple;
import org.domain.validators.Validator;

import java.time.LocalDateTime;

public class PrietenieFileRepository extends AbstractFileRepository<Tuple<Long, Long>, Prietenie> {

    public PrietenieFileRepository(Validator<Prietenie> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    protected Prietenie extractEntity(String line) {
        String[] fields = line.split(";", -1);

        Long idA = Long.parseLong(fields[0]);
        Long idB = Long.parseLong(fields[1]);
        Long id1 = Math.min(idA, idB);
        Long id2 = Math.max(idA, idB);
        Prietenie prietenie = new Prietenie(id1, id2);
        prietenie.setDate(LocalDateTime.parse(fields[2])); // reconstituim data

        return prietenie;
    }

    @Override
    protected String createEntityAsString(Prietenie entity) {
        return entity.getId().getLeft() + ";" + entity.getId().getRight() + ";" + entity.getDate();
    }
}