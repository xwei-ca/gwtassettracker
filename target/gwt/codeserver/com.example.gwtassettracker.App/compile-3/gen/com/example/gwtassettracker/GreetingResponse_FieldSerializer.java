package com.example.gwtassettracker;

import com.google.gwt.user.client.rpc.SerializationException;
import com.google.gwt.user.client.rpc.SerializationStreamReader;
import com.google.gwt.user.client.rpc.SerializationStreamWriter;
import com.google.gwt.user.client.rpc.impl.ReflectionHelper;

@SuppressWarnings("deprecation")
public class GreetingResponse_FieldSerializer implements com.google.gwt.user.client.rpc.impl.TypeHandler {
  private static native java.lang.String getGreeting(com.example.gwtassettracker.GreetingResponse instance) /*-{
    return instance.@com.example.gwtassettracker.GreetingResponse::greeting;
  }-*/;
  
  private static native void setGreeting(com.example.gwtassettracker.GreetingResponse instance, java.lang.String value) 
  /*-{
    instance.@com.example.gwtassettracker.GreetingResponse::greeting = value;
  }-*/;
  
  private static native java.lang.String getServerInfo(com.example.gwtassettracker.GreetingResponse instance) /*-{
    return instance.@com.example.gwtassettracker.GreetingResponse::serverInfo;
  }-*/;
  
  private static native void setServerInfo(com.example.gwtassettracker.GreetingResponse instance, java.lang.String value) 
  /*-{
    instance.@com.example.gwtassettracker.GreetingResponse::serverInfo = value;
  }-*/;
  
  private static native java.lang.String getUserAgent(com.example.gwtassettracker.GreetingResponse instance) /*-{
    return instance.@com.example.gwtassettracker.GreetingResponse::userAgent;
  }-*/;
  
  private static native void setUserAgent(com.example.gwtassettracker.GreetingResponse instance, java.lang.String value) 
  /*-{
    instance.@com.example.gwtassettracker.GreetingResponse::userAgent = value;
  }-*/;
  
  public static void deserialize(SerializationStreamReader streamReader, com.example.gwtassettracker.GreetingResponse instance) throws SerializationException {
    setGreeting(instance, streamReader.readString());
    setServerInfo(instance, streamReader.readString());
    setUserAgent(instance, streamReader.readString());
    
  }
  
  public static com.example.gwtassettracker.GreetingResponse instantiate(SerializationStreamReader streamReader) throws SerializationException {
    return new com.example.gwtassettracker.GreetingResponse();
  }
  
  public static void serialize(SerializationStreamWriter streamWriter, com.example.gwtassettracker.GreetingResponse instance) throws SerializationException {
    streamWriter.writeString(getGreeting(instance));
    streamWriter.writeString(getServerInfo(instance));
    streamWriter.writeString(getUserAgent(instance));
    
  }
  
  public Object create(SerializationStreamReader reader) throws SerializationException {
    return com.example.gwtassettracker.GreetingResponse_FieldSerializer.instantiate(reader);
  }
  
  public void deserial(SerializationStreamReader reader, Object object) throws SerializationException {
    com.example.gwtassettracker.GreetingResponse_FieldSerializer.deserialize(reader, (com.example.gwtassettracker.GreetingResponse)object);
  }
  
  public void serial(SerializationStreamWriter writer, Object object) throws SerializationException {
    com.example.gwtassettracker.GreetingResponse_FieldSerializer.serialize(writer, (com.example.gwtassettracker.GreetingResponse)object);
  }
  
}
