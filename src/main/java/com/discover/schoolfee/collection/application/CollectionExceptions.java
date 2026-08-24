package com.discover.schoolfee.collection.application;
public final class CollectionExceptions { private CollectionExceptions(){}
 public static class NotFound extends RuntimeException { public NotFound(String m){super(m);} }
 public static class Conflict extends RuntimeException { public Conflict(String m){super(m);} }
}
