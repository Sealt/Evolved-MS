package com.benin.evolved.post.recommend;

import com.benin.evolved.post.model.dto.ActionData;
import org.apache.mahout.cf.taste.common.TasteException;
import org.apache.mahout.cf.taste.impl.common.FastByIDMap;
import org.apache.mahout.cf.taste.impl.model.GenericDataModel;
import org.apache.mahout.cf.taste.impl.model.GenericPreference;
import org.apache.mahout.cf.taste.impl.model.GenericUserPreferenceArray;
import org.apache.mahout.cf.taste.impl.neighborhood.NearestNUserNeighborhood;
import org.apache.mahout.cf.taste.impl.recommender.GenericUserBasedRecommender;
import org.apache.mahout.cf.taste.impl.similarity.UncenteredCosineSimilarity;
import org.apache.mahout.cf.taste.model.PreferenceArray;
import org.apache.mahout.cf.taste.neighborhood.UserNeighborhood;
import org.apache.mahout.cf.taste.recommender.RecommendedItem;
import org.apache.mahout.cf.taste.recommender.Recommender;
import org.apache.mahout.cf.taste.similarity.UserSimilarity;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/3 15:14
 */

public class UserBasedRecommender {

    private static List<ActionData> actionDataList;

    public static List<Long> getRecommendResults(Long userId, int size) throws TasteException, IOException {
        FastByIDMap<PreferenceArray> fastByIdMap = new FastByIDMap<>();
        Map<Long, List<ActionData>> map = actionDataList.stream().collect(Collectors.groupingBy(ActionData::getUserId));
        Collection<List<ActionData>> list = map.values();
        for(List<ActionData> userPreferences : list){
            GenericPreference[] array = new GenericPreference[userPreferences.size()];
            for(int i = 0; i < userPreferences.size(); i++){
                ActionData userPreference = userPreferences.get(i);
                GenericPreference item = new GenericPreference(userPreference.getUserId(), userPreference.getTargetId(), userPreference.getValue());
                array[i] = item;
            }
            fastByIdMap.put(array[0].getUserID(), new GenericUserPreferenceArray(Arrays.asList(array)));
        }

        // 创建数据模型
        GenericDataModel dataModel = new GenericDataModel(fastByIdMap);
        //计算相似度
        UserSimilarity similarity = new UncenteredCosineSimilarity(dataModel);
        //计算最近领域：固定数量的邻居
        UserNeighborhood userNeighborhood = new NearestNUserNeighborhood(10, similarity, dataModel);
        //构建推荐器：基于用户的协同过滤算法
        Recommender recommender = new GenericUserBasedRecommender(dataModel, userNeighborhood, similarity);
        //给推荐
        List<RecommendedItem> recommendedItemList = recommender.recommend(userId, size);
        List<Long> itemIds = recommendedItemList.stream().map(RecommendedItem::getItemID).collect(Collectors.toList());

        return itemIds;
    }

    public static void setActionDataList(List<ActionData> actionDataList) {
        UserBasedRecommender.actionDataList = actionDataList;
    }
}
