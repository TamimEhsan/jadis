package jadis.entity;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class RedisList {
    
    LinkedList<String> values = new LinkedList<>();
    
    public void lPush(List<String> newValues) {
        newValues.forEach(value -> values.addFirst(value));
    }

    public void rPush(List<String> newValues) {
        newValues.forEach(value -> values.addLast(value));
    }

    public List<String> lPop(int count) {
        List<String> popped = new ArrayList<>();
        while( values.size() > 0 && count-- > 0 ) {
            popped.add(values.getFirst());
            values.removeFirst();
        }
        return popped;
    }

    public List<String> rPop(int count) {
        List<String> popped = new ArrayList<>();
        while( values.size() > 0 && count-- > 0 ) {
            popped.add(values.getLast());
            values.removeLast();
        }
        return popped;
    }

    public List<String> lRange(int start, int end) {

        if ( start < 0 ) start = values.size() + start;
        if ( end < 0 ) end = values.size() + end;

        start = Math.max(0, start);
        end = Math.min(values.size()-1, end);
        end++;
        if ( start > end ) return List.of();
        return values.subList(start, end);
    }

    public int size() {
        return values.size();
    }
}
