package org.example.eclipseManager.Descriptor;

import org.eclipse.persistence.descriptors.RelationalDescriptor;
import org.eclipse.persistence.mappings.DirectToFieldMapping;
import org.eclipse.persistence.mappings.converters.EnumTypeConverter;
import org.example.entity.Import;
import org.example.entity.ImportStatus;

public class ImportHistoryDescriptor {
    public static RelationalDescriptor buildImportHistoryDescriptor() {
        RelationalDescriptor importDescriptor = new RelationalDescriptor();
        importDescriptor.setJavaClass(Import.class);
        importDescriptor.setTableName("IMPORTS");
        importDescriptor.addPrimaryKeyFieldName("IMPORTS.ID");

        DirectToFieldMapping id = new DirectToFieldMapping();
        id.setAttributeName("id");
        id.setFieldName("IMPORTS.ID");
        importDescriptor.addMapping(id);
        importDescriptor.setSequenceNumberFieldName("IMPORTS.ID");
        importDescriptor.setSequenceNumberName("imports_id_seq");

        DirectToFieldMapping status = new DirectToFieldMapping();
        status.setAttributeName("importStatus");
        status.setFieldName("IMPORTS.STATUS");
        EnumTypeConverter enumTypeConverter = new EnumTypeConverter(status, ImportStatus.class, false);
        status.setConverter(enumTypeConverter);
        importDescriptor.addMapping(status);

        DirectToFieldMapping importedCount = new DirectToFieldMapping();
        importedCount.setAttributeName("importedCount");
        importedCount.setFieldName("IMPORTS.IMPORTED_COUNT");
        importDescriptor.addMapping(importedCount);

        return importDescriptor;
    }
}

