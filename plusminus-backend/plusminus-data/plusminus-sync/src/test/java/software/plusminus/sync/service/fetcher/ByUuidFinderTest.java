package software.plusminus.sync.service.fetcher;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import software.plusminus.data.repository.DataRepository;
import software.plusminus.sync.EntityWithUuid;
import software.plusminus.sync.SyncIntegrationTest;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static software.plusminus.check.Checks.check;

public class ByUuidFinderTest extends SyncIntegrationTest {

    @Autowired
    private DataRepository repository;
    
    private UUID uuid;
    private EntityWithUuid entity;
    
    @Before
    public void before() {
        uuid = UUID.randomUUID();
        entity = new EntityWithUuid();
        entity.setUuid(uuid);
        entity.setMyField("test value");
        
        repository.save(entity);
    }
    
    @After
    public void after() {
        repository.delete(entity);
    }
    
    @Test
    public void fetchEntityByUuid() {
        List<EntityWithUuid> fetched = byUuidFinder().findAll(EntityWithUuid.class,
                Collections.singletonList(uuid.toString()));
        check(fetched).hasSize(1);
        check(fetched.get(0)).isLike(entity);
    }

    @Test
    public void fetchMissedUuid() {
        List<EntityWithUuid> fetched = byUuidFinder().findAll(EntityWithUuid.class,
                Collections.singletonList(UUID.randomUUID().toString()));
        check(fetched).isEmpty();
    }

}