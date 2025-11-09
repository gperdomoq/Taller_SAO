package co.edu.uniandes.dse.ORManager_Back.podam;

import java.lang.annotation.Annotation;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;

import uk.co.jemos.podam.common.AttributeStrategy;

public class RangoHoraInicioStrategy implements AttributeStrategy<LocalTime> {
    private Random r = new Random();

    @Override
    public LocalTime getValue(Class<?> attrType, List<Annotation> attrAnnotations) {
        return LocalTime.of(r.nextInt(20), r.nextInt(60)); // 00:00 - 19:59
    }
}
