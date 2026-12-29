import java.util.ArrayList;
import java.util.List;

public class Test {


    static class Todo{
        int id;//代办的id
        String text;//代办的文本内容

        public Todo(int id, String text) {
            this.id = id;
            this.text = text;
        }//代办的构造方法
    }


    public static void main(String[] args) {
        List<Todo> todos = new ArrayList<>();


        todos.add(new Todo(1,"第一条test数据"));
        todos.add(new Todo(2,"第二条test数据"));
        todos.add(new Todo(3,"第三条test数据"));
        todos.add(new Todo(4,"第四条test数据"));

        System.out.println("现在一共有"+todos.size()+"条数据");

        for (int i = 0; i < todos.size(); i++) {
                Todo t = todos.get(i);
            System.out.println("第"+(i+1)+"条："+t.id+","+t.text);
        }


    }



}
