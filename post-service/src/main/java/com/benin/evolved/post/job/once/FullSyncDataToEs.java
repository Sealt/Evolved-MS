package com.benin.evolved.post.job.once;

/**
 * @Author Benin
 * @Description
 * @Since 2024/5/2 17:09
 */

//public class FullSyncDataToEs implements CommandLineRunner { TODO 改造为给search服务提供数据
//
//    @Resource
//    private IInfoService infoService;
//    @Resource
//    private InfoEsDao infoEsDao;
//    @Resource
//    private ResEsDao resEsDao;
//    @Resource
//    private NodeEsDao nodeEsDao;
//    @Resource
//    private IResourceService resourceService;
//    @Resource
//    private INodeService nodeService;
//
//    @Override
//    public void run(String... args) {
//        List<Info> infoList = infoService.list();
//        List<com.benin.evolved.model.entity.Resource> resourceList = resourceService.list();
//        List<Node> nodeList = nodeService.list();
//        if (!CollectionUtil.isEmpty(infoList)) {
//            List<InfoEsDTO> infoEsDTOList = infoList.stream().map(InfoEsDTO::objToDto).collect(Collectors.toList());
//            final int pageSize = 500;
//            int total = infoEsDTOList.size();
//            log.info("FullSync-[Info]ToEs start, total {}", total);
//            for (int i = 0; i < total; i += pageSize) {
//                int end = Math.min(i + pageSize, total);
//                log.info("sync from {} to {}", i, end);
//                infoEsDao.saveAll(infoEsDTOList.subList(i, end));
//            }
//            log.info("FullSync-[Info]ToEs end, total {}", total);
//        }
//        if (!CollectionUtil.isEmpty(resourceList)) {
//            List<ResEsDTO> resEsDTOList = resourceList.stream().map(ResEsDTO::objToDto).collect(Collectors.toList());
//            final int pageSize = 500;
//            int total = resEsDTOList.size();
//            log.info("FullSync[Res]ToEs start, total {}", total);
//            for (int i = 0; i < total; i += pageSize) {
//                int end = Math.min(i + pageSize, total);
//                log.info("sync from {} to {}", i, end);
//                resEsDao.saveAll(resEsDTOList.subList(i, end));
//            }
//            log.info("FullSync[Res]ToEs end, total {}", total);
//        }
//        if (!CollectionUtil.isEmpty(nodeList)) {
//            List<NodeEsDTO> resEsDTOList = nodeList.stream().map(NodeEsDTO::objToDto).collect(Collectors.toList());
//            final int pageSize = 500;
//            int total = resEsDTOList.size();
//            log.info("FullSync[Node]ToEs start, total {}", total);
//            for (int i = 0; i < total; i += pageSize) {
//                int end = Math.min(i + pageSize, total);
//                log.info("sync from {} to {}", i, end);
//                nodeEsDao.saveAll(resEsDTOList.subList(i, end));
//            }
//            log.info("FullSync[Node]ToEs end, total {}", total);
//        }
//    }
//}
