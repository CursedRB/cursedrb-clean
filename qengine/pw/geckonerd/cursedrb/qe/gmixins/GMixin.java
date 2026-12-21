package pw.geckonerd.cursedrb.qe.gmixins;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface GMixin {
    public String of();

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    public static @interface MethodInjection {
        public InjectSpot at();
        public String descriptor();
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    public static @interface ConstructorInjection {
        public InjectSpot at();
        public String descriptor();
    }

    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public static @interface ExprEditorInjection {
        public String descriptor();
    }

    public static enum InjectSpot {
        Before,
        After,
        Manual;
    }
}
