package model;

public class Document {
    private int id;
    private String name, type, topic, path;

    public Document(int id, String name, String type, String topic, String path) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.topic = topic;
        this.path = path;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getTopic() { return topic; }
    public String getPath() { return path; }
}
