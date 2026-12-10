package org.example.eclipseManager.Descriptor;

import org.eclipse.persistence.descriptors.RelationalDescriptor;
import org.eclipse.persistence.mappings.DirectToFieldMapping;
import org.example.entity.Human;

public class HumanDescriptor {

    public static RelationalDescriptor buildHumanDescriptor() {
        RelationalDescriptor human_descriptor = new RelationalDescriptor();
        human_descriptor.setJavaClass(Human.class);
        human_descriptor.setTableName("HUMAN");
        human_descriptor.addPrimaryKeyFieldName("HUMAN.ID");

        DirectToFieldMapping id = new DirectToFieldMapping();
        id.setAttributeName("id");
        id.setFieldName("HUMAN.ID");
        human_descriptor.addMapping(id);

        human_descriptor.setSequenceNumberFieldName("HUMAN.ID");
        human_descriptor.setSequenceNumberName("human_id_seq");

        DirectToFieldMapping passportId = new DirectToFieldMapping();
        passportId.setAttributeName("passportId");
        passportId.setFieldName("HUMAN.PASSPORT_ID");
        human_descriptor.addMapping(passportId);

        DirectToFieldMapping height = new DirectToFieldMapping();
        height.setAttributeName("height");
        height.setFieldName("HUMAN.HEIGHT");
        human_descriptor.addMapping(height);

        return human_descriptor;
    }
}
