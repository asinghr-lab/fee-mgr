package com.discover.schoolfee.school.application;
public final class SchoolExceptions {
 private SchoolExceptions(){}
 public static class NotFound extends RuntimeException { public NotFound(String m){super(m);} }
 public static class Duplicate extends RuntimeException { public Duplicate(String m){super(m);} }
}
