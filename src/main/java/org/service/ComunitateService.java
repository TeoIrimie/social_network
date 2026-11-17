package org.service;

import org.domain.Prietenie;
import org.domain.Utilizator;
import org.repository.Repository;
import org.domain.Tuple;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Service for graph algorithms regarding communities. using strea api */
public class ComunitateService {
    private final Repository<Long, Utilizator> repoUtilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;




    /**
     * Constructor for ComunitateService.
     * @param repoUtilizatori the repository for utilizatori
     * @param repoPrietenii the repository for prietenii
     */
    public ComunitateService(Repository<Long, Utilizator> repoUtilizatori,
                             Repository<Tuple<Long, Long>, Prietenie> repoPrietenii) {
        this.repoUtilizatori = repoUtilizatori;
        this.repoPrietenii = repoPrietenii;
    }





//graf-neorientat
//nod-id, prietenie muchie
// lista de adiecenta- map- chei=id val=listaveciniilor
    private Map<Long, List<Long>> createAdjacencyList() {
        return StreamSupport.stream(repoUtilizatori.findAll().spliterator(), false)
                .collect(Collectors.toMap(//transforma in map
                        Utilizator::getId, // Cheia IDutilizatorului      //stream secundar pt toate friendship
                        u -> StreamSupport.stream(repoPrietenii.findAll().spliterator(), false)
                                .filter(p -> p.getId().getLeft().equals(u.getId()) || p.getId().getRight().equals(u.getId()))//prietenii cu uitliz
                                .map(p -> p.getId().getLeft().equals(u.getId()) ? p.getId().getRight() : p.getId().getLeft())
                                .collect(Collectors.toList())//aduna in lista
                ));
    }



    /**
     * Calculates the number of communities (connected components) in the network.
     * @return the number of communities
     */
//ne componente conexe
    //visited-fiecare nod- notvisited=++comunitate noua deci la fiecare dfs
    public int getNrOfCommunities() {
        Map<Long, List<Long>> adjList = createAdjacencyList();
        Set<Long> visited = new HashSet<>();

        // Filtram nodurile nevizitate, rulam DFS pentru fiecare si le numaram
        return (int) adjList.keySet().stream()//stream pt toate idurile de utilizator
                .filter(nodeId -> !visited.contains(nodeId))//not nevizitat- yay comunitate noua
                .map(nodeId -> {
                    dfs(nodeId, adjList, visited, new ArrayList<>());
                    return nodeId;
                })
                .count();//de cate ori s-a gasit un cod nevizitat=>comunitati
    }

    private void dfs(Long node, Map<Long, List<Long>> adjList, Set<Long> visited, List<Long> component) {
        visited.add(node);
        component.add(node);

//        // sugestie parcurgem vecinii nevizitati cu stream si filter
//        adjList.get(node).stream()//ia lista de vecinii ai nodului curent
//                .filter(neighbor -> !visited.contains(neighbor))//pastreaza doar vecinii nevizitati
//                .forEach(neighbor -> dfs(neighbor, adjList, visited, component));//pt fiecare vecin de mai sus DFS

        List<Long> neighbors = adjList.get(node);
        if (neighbors != null) {
            neighbors.stream()
                    .filter(neighbor -> !visited.contains(neighbor))
                    .forEach(neighbor -> dfs(neighbor, adjList, visited, component));}
    }


    /**
     * Finds the most sociable community (the connected component with the longest path).
     * @return a list of user IDs representing the most sociable community
     */
    public List<Long> getMostSociableCommunity() {
        Map<Long, List<Long>> adjList = createAdjacencyList();
        Set<Long> visited = new HashSet<>();

        return adjList.keySet().stream()//gaseste nodul de pornire a fiecarui cumunitati....
                .filter(nodeId -> !visited.contains(nodeId))//... nevizitate
                .map(nodeId -> {
                    List<Long> component = new ArrayList<>();
                    dfs(nodeId, adjList, visited, component);
                    return component;
                })
                .max(Comparator.comparingInt(component -> getLongestPathInComponent(component, adjList)))
                .orElseGet(ArrayList::new);
    }
//ia componenta conexa si porneste o noua cautare
    private int getLongestPathInComponent(List<Long> nodes, Map<Long, List<Long>> adjList) {
        return nodes.stream()
                .mapToInt(node -> dfsLongestPath(node, adjList, new HashSet<>()))
                .max()
                .orElse(0);
    }
//backtracking ca sa gaseasca cel mai lung de oriunde din componenta
    private int dfsLongestPath(Long node, Map<Long, List<Long>> adjList, Set<Long> visited) {
        visited.add(node);

        int maxDepth = adjList.get(node).stream()
                .filter(neighbor -> !visited.contains(neighbor))
                .mapToInt(neighbor -> dfsLongestPath(neighbor, adjList, visited))
                .max()
                .orElse(0);

        visited.remove(node);
        return maxDepth + 1;
    }
}