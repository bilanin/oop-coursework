package oop.reflection;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

public class Lab2 {
  private static RepeatableService service = new RepeatableService();

  public static void main(String[] args) {
    try {
      invoke(service);
    } catch (ReflectiveOperationException e) {
      System.out.println("Failed to invoke methods in RepeatableService: " + e.getMessage());
    }
  }

  private static void invoke(Object target) throws ReflectiveOperationException {
    for (Method method : target.getClass().getDeclaredMethods()) {
      int modifiers = method.getModifiers();
      Repeat repeat = method.getAnnotation(Repeat.class);

      if (repeat == null || !(Modifier.isProtected(modifiers) || Modifier.isPrivate(modifiers))) {
        continue;
      }

      int count = repeat.value();

      if (count < 0) {
        throw new ReflectiveOperationException("Negative repeat: " + method.getName());
      }

      if (count == 0) {
        continue;
      }

      Object[] arguments = createArguments(method.getParameterTypes(), new HashSet<>());

      method.setAccessible(true);

      for (int i = 0; i < count; i++) {
        method.invoke(target, arguments);
      }
    }
  }

  private static Object[] createArguments(
      Class<?>[] types,
      Set<Class<?>> constructing) throws ReflectiveOperationException {
    Object[] arguments = new Object[types.length];

    for (int i = 0; i < types.length; i++) {
      arguments[i] = createArgument(types[i], constructing);
    }

    return arguments;
  }

  private static Object createArgument(Class<?> type, Set<Class<?>> constructing) throws ReflectiveOperationException {
    if (type == String.class)
      return "sample";
    if (type == boolean.class || type == Boolean.class)
      return false;
    if (type == char.class || type == Character.class)
      return 'A';
    if (type == int.class || type == Integer.class)
      return 0;
    if (type == byte.class || type == Byte.class)
      return (byte) 0;
    if (type == short.class || type == Short.class)
      return (short) 0;
    if (type == long.class || type == Long.class)
      return 0L;
    if (type == float.class || type == Float.class)
      return 0.0F;
    if (type == double.class || type == Double.class)
      return 0.0;
    if (type.isArray())
      return Array.newInstance(type.getComponentType(), 0);
    if (type.isEnum()) {
      Object[] constants = type.getEnumConstants();

      if (constants.length == 0) {
        throw new ReflectiveOperationException("Empty enum: " + type.getName());
      }

      return constants[0];
    }

    if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
      throw new ReflectiveOperationException("Cannot instantiate interface or abstract class: " + type.getName());
    }

    if (!constructing.add(type)) {
      throw new ReflectiveOperationException("Cyclic constructor dependency: " + type.getName());
    }

    try {
      var constructors = type.getDeclaredConstructors();

      if (constructors.length == 0) {
        throw new ReflectiveOperationException("No constructor: " + type.getName());
      }

      var constructor = constructors[0];

      for (var candidate : constructors) {
        if (candidate.getParameterCount() < constructor.getParameterCount()) {
          constructor = candidate;
        }
      }

      Object[] arguments = createArguments(constructor.getParameterTypes(), constructing);

      constructor.setAccessible(true);
      return constructor.newInstance(arguments);
    } finally {
      constructing.remove(type);
    }
  }
}
