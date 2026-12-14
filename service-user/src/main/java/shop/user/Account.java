package shop.user;

import shop.common.*;
import static shop.common.Support.*;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import lombok.Data;

@Data @TableName("account")
public class Account {
    @TableId(type=IdType.AUTO) private Long id;
    private String name,email,pass,role;
    private Boolean active;
}
@Mapper interface Accounts extends BaseMapper<Account> {}
