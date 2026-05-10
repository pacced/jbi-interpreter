package func;

import value.Value;

import java.util.List;

public interface Function {
    Value invoke(List<Value> args);
}
