package com.eczane.service;

import com.eczane.database.DatabaseManager;
import com.eczane.repository.IlacRepository;
import com.eczane.repository.LogRepository;
import com.eczane.repository.SatisRepository;
import com.eczane.repository.SequenceRepository;
import com.eczane.repository.StokRepository;
import com.eczane.repository.TedarikciGecmisRepository;
import com.eczane.repository.TedarikciRepository;

/**
 * Uygulama genelindeki servis ve repository bağımlılıklarını bir araya getiren merkez konteyner.
 */
public class ServiceContext {

    private static ServiceContext defaultInstance;

    private final DatabaseManager databaseManager;
    private final TedarikciService tedarikciService;
    private final IlacService ilacService;
    private final StokService stokService;
    private final SatisService satisService;
    private final TedarikciGecmisService tedarikciGecmisService;
    private final DashboardService dashboardService;

    public ServiceContext(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;

        SequenceRepository sequenceRepo = new SequenceRepository();
        TedarikciRepository tedarikciRepo = new TedarikciRepository(databaseManager, sequenceRepo);
        IlacRepository ilacRepo = new IlacRepository(databaseManager, sequenceRepo);
        StokRepository stokRepo = new StokRepository(databaseManager);
        SatisRepository satisRepo = new SatisRepository(databaseManager, sequenceRepo);
        TedarikciGecmisRepository gecmisRepo = new TedarikciGecmisRepository(databaseManager, sequenceRepo);
        LogRepository logRepo = new LogRepository(databaseManager);

        this.tedarikciService = new TedarikciService(databaseManager, tedarikciRepo, logRepo);
        this.ilacService = new IlacService(databaseManager, ilacRepo, stokRepo, tedarikciRepo, gecmisRepo, logRepo);
        this.stokService = new StokService(databaseManager, stokRepo, ilacRepo, tedarikciRepo, gecmisRepo, logRepo);
        this.satisService = new SatisService(databaseManager, satisRepo, stokRepo, ilacRepo, logRepo);
        this.tedarikciGecmisService = new TedarikciGecmisService(gecmisRepo, tedarikciRepo);
        this.dashboardService = new DashboardService(stokService, satisRepo, tedarikciRepo, logRepo);
    }

    public static synchronized ServiceContext getDefault() {
        if (defaultInstance == null) {
            defaultInstance = new ServiceContext(DatabaseManager.getInstance());
        }
        return defaultInstance;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public TedarikciService getTedarikciService() {
        return tedarikciService;
    }

    public IlacService getIlacService() {
        return ilacService;
    }

    public StokService getStokService() {
        return stokService;
    }

    public SatisService getSatisService() {
        return satisService;
    }

    public TedarikciGecmisService getTedarikciGecmisService() {
        return tedarikciGecmisService;
    }

    public DashboardService getDashboardService() {
        return dashboardService;
    }
}
