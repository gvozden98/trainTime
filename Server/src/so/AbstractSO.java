package so;

import domain.AbstractDomainObject;
import repository.DbRepository;
import repository.DbRepositoryGeneric;
import repository.Repository;

public abstract class AbstractSO {

    protected final Repository<AbstractDomainObject> broker;

    public AbstractSO() {
        this.broker = new DbRepositoryGeneric();
    }

    public void execute(Object object) throws Exception {
        try {
            startTransaction();
            validate(object);
            executeOperation(object);
            commitTransaction();
        } catch (Exception e) {
            rollbackTransaction();
            System.out.println("Rollback izvrsen, greska " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    protected abstract void executeOperation(Object object) throws Exception;

    protected abstract void validate(Object object) throws Exception;

    private void startTransaction() throws Exception {
        ((DbRepository) broker).connect();
    }

    private void commitTransaction() throws Exception {
        ((DbRepository) broker).commit();
    }

    private void rollbackTransaction() throws Exception {
        ((DbRepository) broker).rollback();
    }
}
