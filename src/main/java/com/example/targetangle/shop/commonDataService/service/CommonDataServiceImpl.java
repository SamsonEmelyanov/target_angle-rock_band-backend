package com.example.targetangle.shop.commonDataService.service;

import com.example.targetangle.shop.commonDataService.dao.sql.categories.*;
import com.example.targetangle.shop.commonDataService.dao.sql.images.BrandImagesRepository;
import com.example.targetangle.shop.commonDataService.dao.sql.images.CarouselImagesRepository;
import com.example.targetangle.shop.commonDataService.dao.sql.images.ApparelImagesRepository;
import com.example.targetangle.shop.commonDataService.dao.sql.info.*;
import com.example.targetangle.shop.commonDataService.dto.*;
import com.example.targetangle.shop.commonDataService.entity.sql.images.BrandImages;
import com.example.targetangle.shop.commonDataService.entity.sql.images.CarouselImages;
import com.example.targetangle.shop.commonDataService.entity.sql.images.ApparelImages;
import com.example.targetangle.shop.commonDataService.entity.sql.info.ProductInfo;
import com.example.targetangle.shop.commonDataService.entity.sql.info.SongInfo;
import com.example.targetangle.shop.commonDataService.model.FilterAttributesResponse;
import com.example.targetangle.shop.commonDataService.model.HomeTabsDataResponse;
import com.example.targetangle.shop.commonDataService.model.MainScreenResponse;
import com.example.targetangle.shop.commonDataService.model.SearchSuggestionResponse;
import com.example.targetangle.shop.commonDataService.service.interfaces.CommonDataService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.javatuples.Pair;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CommonDataServiceImpl implements CommonDataService {

    private final ProductInfoRepository productInfoRepository;
    private final GenderCategoryRepository genderCategoryRepository;
    private final ApparelCategoryRepository apparelCategoryRepository;
    private final ProductBrandCategoryRepository productBrandCategoryRepository;
    private final BrandImagesRepository brandImagesRepository;
    private final ApparelImagesRepository apparelImagesRepository;
    private final CarouselImagesRepository carouselImagesRepository;
    private final SortByCategoryRepository sortByCategoryRepository;
    private final SongInfoRepository songInfoRepository;
    private final ModelMapper modelMapper;

    private HashMap<String, String> getConditionMapFromQuery(String queryParams) {
        // append :: at the end so that we can split even if there is just one condition
        // for eg ?q=brand=1::
        queryParams = queryParams.concat("::");
        String[] separatedConditions = queryParams.split("::");

        if (separatedConditions.length > 0) {
            HashMap<String, String> conditionMap = new HashMap<>();
            for (String condition : separatedConditions) {
                String[] categories = condition.split("=");
                if (categories.length > 1) {
                    conditionMap.put(categories[0], categories[1]);
                }
            }
            return conditionMap;
        }
        return null;
    }


    public MainScreenResponse getHomeScreenData(String apiName) {

        List<BrandImages> brandList = brandImagesRepository.getAllData();
        Type listType = new TypeToken<List<BrandImagesDTO>>() {
        }.getType();
        List<BrandImagesDTO> brandDTOList = modelMapper.map(brandList, listType);

        List<ApparelImages> apparelList = apparelImagesRepository.getAllData();
        listType = new TypeToken<List<ApparelImagesDTO>>() {
        }.getType();
        List<ApparelImagesDTO> apparelDTOList = modelMapper.map(apparelList, listType);

        List<CarouselImages> carouselList = carouselImagesRepository.getAllData();

        return new MainScreenResponse(brandDTOList, apparelDTOList, carouselList);
    }


    public FilterAttributesResponse getFilterAttributesByProducts(String queryParams) {
        HashMap<String, String> conditionMap = getConditionMapFromQuery(queryParams);

        if (conditionMap != null && !conditionMap.isEmpty()) {
            FilterAttributesResponse filterAttributesResponse = productInfoRepository.getFilterAttributesByProducts(conditionMap);
            filterAttributesResponse.setSortby(sortByCategoryRepository.getAllData());
            return filterAttributesResponse;
        }
        return null;
    }


    public ProductInfoDTO getProductsByCategories(String queryParams) {

        HashMap<String, String> conditionMap = getConditionMapFromQuery(queryParams);
        ProductInfoDTO productInfoDTO = null;

        if (conditionMap != null && !conditionMap.isEmpty()) {
            Pair<Long, List<ProductInfo>> result = productInfoRepository.getProductsByCategories(conditionMap);
            if (result != null) {
                productInfoDTO = new ProductInfoDTO(result.getValue0(), result.getValue1());

            }
        }
        return productInfoDTO;
    }


    public HashMap<Integer, ProductInfo> getProductsById(String queryParams) {

        String[] productIds = queryParams.split(",");
        HashMap<Integer, ProductInfo> resultMap = null;

        if (productIds.length > 0) {
            List<ProductInfo> result = productInfoRepository.getProductsById(productIds);

            if (result != null) {
                resultMap = new HashMap<>();
                for (ProductInfo info : result) {
                    resultMap.put(info.getId(), info);
                }
            }
        }

        return resultMap;
    }

    @Tool("Получить весь список товаров из магазина")
    public List <ProductInfo> getAllProduct(){
        return productInfoRepository.findAll();
    }

    @Tool("Получить список песен группы:" +
            "1. ГЕТТО\n: жанр - альтернативный рок," +
            "2. Забвение\n : жанр - метал," +
            "3. Судьба\n: жанр - альтернативный рок," +
            "4. Ведьма-ночь\n: жанр - альтернативный рок," +
            "5. Вперед\n: жанр - метал," +
            "6. Игра\n: жанр - метал," +
            "7. Ракурс цели\n: жанр - альтернативный рок/метал," +
            "8. Живи, пока живой...\n: жанр - поп-рок," +
            "9. Метрополитен\n: жанр - альтернативный рок," +
            "10. Шторм\n: жанр - метал.")
    @Override
    public List<SongInfo> getAllSongs() {
        return songInfoRepository.findAll();
    }

    public HomeTabsDataResponse getBrandsAndApparelsByGender(String apiName) {
        return productInfoRepository.getBrandsAndApparelsByGender();
    }

    public SearchSuggestionResponse getSearchSuggestionList() {
        return new SearchSuggestionResponse(genderCategoryRepository.getAllData(),
                productBrandCategoryRepository.getAllData(), apparelCategoryRepository.getAllData(),
                productInfoRepository.getGenderAndApparelByIdAndName(),
                productInfoRepository.getGenderAndBrandByIdAndName(),
                productInfoRepository.getApparelAndBrandByIdAndName(),
                productInfoRepository.getGenderApparelBrandByIdAndName(),
                productInfoRepository.getProductByName());
    }

}
