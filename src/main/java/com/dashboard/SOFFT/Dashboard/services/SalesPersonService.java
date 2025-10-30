package com.dashboard.SOFFT.Dashboard.services;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.dto.SalesmanOption;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesPersonService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalesPersonService implements ISalesPersonService {

    private final SalesPersonRepository repo;

    @Override
    public List<SalesmanOption> getAllSalesmen() {
        List<SalesPersonEntity> list = repo.findAllByOrderByNameAsc();
        return list.stream()
                .filter(sp -> sp.getName() != null && !sp.getName().isBlank())
                .map(sp -> new SalesmanOption(sp.getUuid().toString(), sp.getName().trim()))
                .collect(Collectors.toList());
    }
}
