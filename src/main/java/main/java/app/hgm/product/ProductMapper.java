package main.java.app.hgm.product;

import java.util.List;
import org.apache.ibatis.annotations.Param;

public abstract interface ProductMapper
{
  public abstract int countByExample(ProductExample paramProductExample);

  public abstract int deleteByExample(ProductExample paramProductExample);

  public abstract int deleteByPrimaryKey(Integer paramInteger);

  public abstract int insert(ProductVO paramProductVO);

  public abstract int insertSelective(ProductVO paramProductVO);

  public abstract List<ProductVO> selectByExample(ProductExample paramProductExample);

  public abstract ProductVO selectByPrimaryKey(Integer paramInteger);

  public abstract int updateByExampleSelective(@Param("record") ProductVO paramProductVO, @Param("example") ProductExample paramProductExample);

  public abstract int updateByExample(@Param("record") ProductVO paramProductVO, @Param("example") ProductExample paramProductExample);

  public abstract int updateByPrimaryKeySelective(ProductVO paramProductVO);

  public abstract int updateByPrimaryKey(ProductVO paramProductVO);
}