package org.example.repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.persistence.sessions.DatabaseSession;
import org.eclipse.persistence.sessions.UnitOfWork;
import org.example.entity.Import;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ImportRepository {
    @Inject
    DatabaseSession databaseSession;

    public Import save(Import anImport) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        Import persisted = (Import) unitOfWork.registerNewObject(anImport);
        unitOfWork.commit();
        return persisted;
    }

    public List<Import> findImportPage(int page, int size) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        int filter = (page - 1) * size;
        List<Import> allImports = unitOfWork.readAllObjects(Import.class);
        List<Import> result = allImports.stream().skip(filter).limit(size).collect(Collectors.toList());
        return result;
    }

    public long countImports() {
        List<Import> all = (List<Import>) databaseSession.readAllObjects(Import.class);
        return all.size();
    }

}